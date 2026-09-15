#!/usr/bin/env bash
# WSL/Linux: bash build_all_and_deploy.sh [0]
# Level 0 deploys existing JARs. Levels 1 (package) and 2 (compile) are not implemented.
# This lower-level deploy script is called by ../../auto_deploy_eGPS2.sh Step 1, and can also run independently.
set -Eeuo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
RELEASE_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
ASSERTS_DIR="$RELEASE_ROOT/asserts"
mkdir -p "$SCRIPT_DIR/log"
RUN_DIR="$(mktemp -d "$SCRIPT_DIR/log/deploy-$(date +%Y%m%d-%H%M%S).XXXXXX")"
exec > >(tee "$RUN_DIR/run.log") 2>&1
updated=0
unchanged=0
zips=0
current="argument validation"
trap 'code=$?; printf "[ERROR] Failed: %s (line %s, exit %s). Updated=%s, unchanged=%s. Logs/backups: %s\n" "$current" "$LINENO" "$code" "$updated" "$unchanged" "$RUN_DIR" >&2; exit "$code"' ERR
fail() { printf '[ERROR] %s\nStage: %s; updated=%s, unchanged=%s; logs/backups: %s\n' "$1" "$current" "$updated" "$unchanged" "$RUN_DIR" >&2; exit 1; }

if (( $# > 1 )); then fail 'Usage: bash build_all_and_deploy.sh [0]'; fi
case "${1:-0}" in
    0) ;;
    1|2) fail "Level $1 is not implemented; no deployment performed." ;;
    *) fail 'Invalid level. Usage: bash build_all_and_deploy.sh [0]' ;;
esac

projects=(egps-base egps-shell egps-chorddiagram egps-heatmap egps-sanky-venn egps-SeqTools egps-pathway.evol.browser egps-mutationPre)
sources=()
hashes=()
destinations=()
source_indexes=()
current="preflight"
for project in "${projects[@]}"; do
    jar_name="$project-0.0.1.jar"
    if [[ "$project" == egps-pathway.evol.browser ]]; then jar_name=egps-pathway.browser-0.0.1.jar; fi
    sources+=("$SCRIPT_DIR/$project/$jar_name")
done
# Original dependency targets, including the shell's own dependency directory.
for ((i=1; i<${#projects[@]}; i++)); do
    for source_index in 0 1; do
        destinations+=("$SCRIPT_DIR/${projects[i]}/dependency-egps")
        source_indexes+=("$source_index")
    done
done
destinations+=("$SCRIPT_DIR/egps-mutationPre/dependency-egps")
source_indexes+=(6)
# Release targets: both Windows dirs, ubuntu, and both jar locations inside the
# macOS .app bundle. Every target directory is unified to the 8 standard JARs.
for release in eGPS_v2_windows_x64/dependency-egps \
    eGPS_v2_windows_x64_selfTest/dependency-egps \
    eGPS_v2_ubuntu_x64/dependency-egps \
    eGPS_v2_macOS_AArch64/eGPS_v2_macOS.app/Contents/Resources/dependency-egps \
    eGPS_v2_macOS_AArch64/eGPS_v2_macOS.app/Contents/Resources/eGPS_lib; do
    for ((i=0; i<${#sources[@]}; i++)); do
        destinations+=("$RELEASE_ROOT/$release")
        source_indexes+=("$i")
    done
done

# Validate all inputs and directories before changing any deployed JAR.
errors=0
for source in "${sources[@]}"; do
    if [[ ! -f "$source" || ! -r "$source" ]]; then
        printf '[ERROR] Missing/unreadable source JAR: %s\n' "$source"
        errors=$((errors + 1))
    fi
done
for destination in "${destinations[@]}"; do
    if [[ ! -d "$destination" || ! -w "$destination" ]]; then
        printf '[ERROR] Missing/unwritable destination: %s\n' "$destination"
        errors=$((errors + 1))
    fi
done
if ! command -v zip >/dev/null 2>&1 || ! command -v unzip >/dev/null 2>&1; then
    printf '[ERROR] zip/unzip not found; required for the green zip step.\n'
    errors=$((errors + 1))
fi
if [[ ! -d "$ASSERTS_DIR" || ! -w "$ASSERTS_DIR" ]]; then
    printf '[ERROR] Missing/unwritable asserts directory: %s\n' "$ASSERTS_DIR"
    errors=$((errors + 1))
fi
if (( errors > 0 )); then fail "Preflight failed ($errors errors); no deployment performed."; fi

printf 'source\tsha256\n' > "$RUN_DIR/sources.tsv"
printf 'status\tsource\ttarget\tsha256\tbackup_directory\n' > "$RUN_DIR/copies.tsv"
for source in "${sources[@]}"; do
    digest="$(sha256sum -- "$source")"
    digest="${digest%% *}"
    hashes+=("$digest")
    printf '%s\t%s\n' "$source" "$digest" >> "$RUN_DIR/sources.tsv"
done
printf '[INFO] Level 0: 8 existing JARs, %s deployment copies. Logs: %s\n' "${#destinations[@]}" "$RUN_DIR"

shopt -s nullglob
for ((i=0; i<${#destinations[@]}; i++)); do
    source_index="${source_indexes[i]}"
    source="${sources[source_index]}"
    expected="${hashes[source_index]}"
    destination="${destinations[i]}"
    jar_name="${source##*/}"
    target="$destination/$jar_name"
    current="$source -> $target"
    matches=()
    # Handle the historical lowercase SeqTools name without leaving duplicate JARs.
    for existing in "$destination"/*; do
        name="${existing##*/}"
        if [[ "${name,,}" == "${jar_name,,}" ]]; then
            [[ -f "$existing" ]] || fail "JAR target is not a regular file: $existing"
            matches+=("$existing")
        fi
    done
    if (( ${#matches[@]} == 1 )); then
        actual="$(sha256sum -- "${matches[0]}")"
        if [[ "${actual%% *}" == "$expected" ]]; then
            unchanged=$((unchanged + 1))
            printf '[UNCHANGED] %s\n' "${matches[0]}"
            printf 'unchanged\t%s\t%s\t%s\t\n' "$source" "${matches[0]}" "$expected" >> "$RUN_DIR/copies.tsv"
            continue
        fi
    fi
    # Verify a staged copy before moving the previous files into the run's backup.
    staged="$(mktemp "$destination/.egps-deploy.XXXXXX")"
    cp -- "$source" "$staged"
    actual="$(sha256sum -- "$staged")"
    [[ "${actual%% *}" == "$expected" ]] || fail "Staged JAR checksum mismatch: $staged"
    backup="$RUN_DIR/backups/$i"
    mkdir -p "$backup"
    for existing in "${matches[@]}"; do
        mv -- "$existing" "$backup/"
    done
    mv -- "$staged" "$target"
    actual="$(sha256sum -- "$target")"
    [[ "${actual%% *}" == "$expected" ]] || fail "Deployed JAR checksum mismatch: $target"
    updated=$((updated + 1))
    printf '[UPDATED] %s\n' "$target"
    printf 'updated\t%s\t%s\t%s\t%s\n' "$source" "$target" "$expected" "$backup" >> "$RUN_DIR/copies.tsv"
done

current="final source integrity check"
for ((i=0; i<${#sources[@]}; i++)); do
    actual="$(sha256sum -- "${sources[i]}")"
    [[ "${actual%% *}" == "${hashes[i]}" ]] || fail "Source changed during deployment: ${sources[i]}"
done

# Green zip step, shared by all levels: rebuild the release zips (whole
# directories, jre included; selfTest is not zipped), plus a Windows no-JRE
# variant with the jre/ tree excluded. Each zip is skipped when nothing
# changed this run and the zip already exists. Old zips are moved into the
# run backup (never deleted with rm).
make_green_zips() {
    printf 'status\tsource_dir\ttarget_zip\tsha256\tbackup_directory\n' > "$RUN_DIR/zips.tsv"
    local zip_backup="$RUN_DIR/backups/zips"
    local release_dir staged_dir staged target_zip digest
    # zip_one <dir_name> <zip_name> [extra zip args, e.g. -x patterns...]
    zip_one() {
        local dir_name="$1" zip_name="$2"; shift 2
        target_zip="$ASSERTS_DIR/$zip_name"
        if [[ -f "$target_zip" ]] && (( updated == 0 )); then
            printf '[SKIPPED] %s (unchanged this run)\n' "$target_zip"
            printf 'skipped\t%s\t%s\t\t\n' "$RELEASE_ROOT/$dir_name" "$target_zip" >> "$RUN_DIR/zips.tsv"
            return
        fi
        release_dir="$RELEASE_ROOT/$dir_name"
        current="green zip: $zip_name"
        # zip refuses a pre-existing 0-byte target, so stage inside a fresh dir.
        staged_dir="$(mktemp -d "$ASSERTS_DIR/.egps-zip.XXXXXX")"
        staged="$staged_dir/archive.zip"
        (cd "$RELEASE_ROOT" && zip -r -q "$staged" "$dir_name" "$@")
        unzip -t "$staged" >/dev/null || fail "Zip integrity check failed: $zip_name"
        digest="$(sha256sum -- "$staged")"; digest="${digest%% *}"
        if [[ -f "$target_zip" ]]; then
            mv -- "$target_zip" "$zip_backup/"
        fi
        mv -- "$staged" "$target_zip"
        rmdir -- "$staged_dir" 2>/dev/null || true
        zips=$((zips + 1))
        printf '[ZIP] %s\n' "$target_zip"
        printf 'updated\t%s\t%s\t%s\t%s\n' "$release_dir" "$target_zip" "$digest" "$zip_backup" >> "$RUN_DIR/zips.tsv"
    }
    mkdir -p "$zip_backup"
    zip_one eGPS_v2_macOS_AArch64 eGPS_v2_macOS_AArch64.zip
    zip_one eGPS_v2_ubuntu_x64 eGPS_v2_ubuntu_x64.zip
    zip_one eGPS_v2_windows_x64 eGPS_v2_windows_x64.zip
    # Windows no-JRE variant: same directory with the jre/ tree excluded.
    zip_one eGPS_v2_windows_x64 eGPS_v2_windows_x64_noJRE.zip \
        -x 'eGPS_v2_windows_x64/jre/*' 'eGPS_v2_windows_x64/jre/'
}

current="green zip step"
make_green_zips
printf '[SUCCESS] Updated=%s, unchanged=%s, verified=%s, zips=%s. Logs/backups: %s\n' "$updated" "$unchanged" "$((updated + unchanged))" "$zips" "$RUN_DIR"
