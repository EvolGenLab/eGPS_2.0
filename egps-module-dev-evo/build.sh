#!/usr/bin/env bash
set -euo pipefail

repo_root=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
stage=${1:-}
action=${2:-}
case "$stage" in
    v1) stage_name=v1_independent_bio_module; jar_name= ;;
    v2) stage_name=v2_adjusted_adapted_to_eGPS; jar_name=my_tutorial_v2.jar ;;
    v3) stage_name=v3_using_voice_run_module; jar_name=my_tutorial_v3.jar ;;
    v4) stage_name=v4_modify_module_toplugin; jar_name=my_tutorial_v4_plugin.jar ;;
    *) printf '%s\n' 'Usage: bash build.sh v1|v2|v3|v4 compile|test|package|verify [--jar-name NAME] [--plugin-install-dir DIR]' >&2; exit 2 ;;
esac
case "$action" in
    compile|test|package|verify) ;;
    *) printf '%s\n' 'Expected compile, test, package, or verify.' >&2; exit 2 ;;
esac
if [[ "$stage" == v1 && ( "$action" == package || "$action" == verify ) ]]; then
    printf '%s\n' 'v1 is standalone; use compile or test.' >&2
    exit 2
fi
shift 2
plugin_install_dir="$HOME/.egps2/config/plugin"
while (( $# )); do
    case "$1" in
        --jar-name) jar_name=${2:?Missing JAR name}; shift 2 ;;
        --plugin-install-dir) plugin_install_dir=${2:?Missing plugin directory}; shift 2 ;;
        *) printf 'Unknown option: %s\n' "$1" >&2; exit 2 ;;
    esac
done

stage_dir="$repo_root/$stage_name"
compile_cp=
if [[ "$stage" == v2 ]]; then
    [[ -d "$repo_root/dependency-egps" ]] || { printf '%s\n' 'Missing root dependency-egps directory.' >&2; exit 1; }
    compile_cp="$repo_root/dependency-egps/*"
elif [[ "$stage" != v1 ]]; then
    host_root="$repo_root/../egps-shell"
    host_classes="$host_root/out/production/egps-shell"
    [[ -d "$host_classes" ]] || { printf 'Missing eGPS host classes: %s\n' "$host_classes" >&2; exit 1; }
    [[ -d "$host_root/dependency-egps" ]] || { printf '%s\n' 'Missing eGPS host dependency directory.' >&2; exit 1; }
    compile_cp="$host_classes:$host_root/dependency-egps/*"
fi

backup() {
    local source_path=$1 backup_dir backup_path
    if [[ -e "$source_path" || -L "$source_path" ]]; then
        backup_dir=$(mktemp -d "$repo_root/output/build-backups/backup.XXXXXX")
        backup_path="$backup_dir/$(basename "$source_path")"
        printf '\n- %s planned build backup: %s -> %s\n' "$(date -u +%FT%TZ)" "$source_path" "$backup_path" >> "$repo_root/AGENTS.md"
        mv "$source_path" "$backup_path"
        printf '%s\n' "- $(date -u +%FT%TZ) completed build backup: $source_path -> $backup_path" >> "$repo_root/AGENTS.md"
    fi
}

mkdir -p "$repo_root/output/build-backups"
work_dir=$(mktemp -d "$repo_root/output/build-backups/build.XXXXXX")
printf '\n- %s %s %s: generated source list and verification files retained in %s\n' "$(date -u +%FT%TZ)" "$stage" "$action" "$work_dir" >> "$repo_root/AGENTS.md"
out_dir="$stage_dir/out"
if [[ "$action" == package || "$action" == verify ]]; then
    out_dir="$stage_dir/package-out"
    find "$stage_dir/src" -type f -name '*.java' ! -path '*/src/test/*' ! -name '*TestMain.java' ! -name TestSupport.java -print > "$work_dir/source-paths.txt"
else
    find "$stage_dir/src" -type f -name '*.java' -print > "$work_dir/source-paths.txt"
fi
LC_ALL=C sort "$work_dir/source-paths.txt" | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' > "$work_dir/sources.txt"
backup "$out_dir"
mkdir -p "$out_dir"
javac -encoding UTF-8 -cp "${compile_cp:-.}" -d "$out_dir" "@$work_dir/sources.txt"
printf 'Compiled %s into %s\n' "$stage" "$out_dir"

if [[ "$action" == test ]]; then
    test_cp="$out_dir${compile_cp:+:$compile_cp}"
    case "$stage" in
        v1) test_classes=(test.AlgorithmUnitTestMain test.HeadlessPngRenderTestMain)
            backup "$stage_dir/output/headless-peptide-property-panel.png" ;;
        v2) test_classes=(test.AlgorithmUnitTestMain test.ModuleIntegrationTestMain) ;;
        v3) test_classes=(voice.AlgorithmUnitTestMain voice.VoiceModuleExecutionTestMain) ;;
        v4) test_classes=(test.AlgorithmUnitTestMain test.PluginModuleExecutionTestMain) ;;
    esac
    cd "$stage_dir"
    for test_class in "${test_classes[@]}"; do
        java -Djava.awt.headless=true "-Duser.home=$work_dir/home" -cp "$test_cp" "$test_class"
    done
    if [[ "$stage" == v1 ]]; then
        java -cp "$test_cp" cli.PeptidePropertyCli --algorithm mw --sequence ACDE
        java -cp "$test_cp" cli.PeptidePropertyCli --algorithm gravy --sequence VVVV
    fi
fi

if [[ "$action" == package || "$action" == verify ]]; then
    jar_path="$repo_root/dependency-egps/$jar_name"
    if [[ "$stage" == v4 ]]; then
        jar_path="$stage_dir/dist/$jar_name"
        cp "$stage_dir/eGPS2.plugin.properties" "$out_dir/eGPS2.plugin.properties"
    fi
    mkdir -p "$(dirname "$jar_path")"
    backup "$jar_path"
    jar --create --file "$jar_path" -C "$out_dir" .
    if [[ "$stage" == v4 ]]; then
        mkdir -p "$plugin_install_dir"
        plugin_install_dir=$(CDPATH= cd -- "$plugin_install_dir" && pwd)
        installed_jar="$plugin_install_dir/$jar_name"
        if [[ "$installed_jar" != "$jar_path" ]]; then
            backup "$installed_jar"
            cp "$jar_path" "$installed_jar"
        fi
        cmp "$jar_path" "$installed_jar"
        printf 'Installed plugin: %s\n' "$installed_jar"
    fi
    printf 'Packaged %s\n' "$jar_path"
fi

if [[ "$action" == verify ]]; then
    jar --list --file "$jar_path" > "$work_dir/entries.txt"
    required_entries=(core/PeptidePropertyService.class)
    case "$stage" in
        v2) required_entries+=(module/PeptidePropertyModuleLoader.class module/PeptidePropertyModuleFace.class) ;;
        v3) required_entries+=(voice/PeptidePropertyVoiceModule.class voice/PeptidePropertyVoiceExecution.class) ;;
        v4) required_entries+=(plugin/PeptidePropertyVoicePlugin.class plugin/PeptidePropertyPluginExecution.class eGPS2.plugin.properties)
            (cd "$work_dir" && jar --extract --file "$jar_path" eGPS2.plugin.properties)
            cmp "$stage_dir/eGPS2.plugin.properties" "$work_dir/eGPS2.plugin.properties" ;;
    esac
    for entry in "${required_entries[@]}"; do
        grep -Fx -- "$entry" "$work_dir/entries.txt" > /dev/null || { printf 'Missing JAR entry: %s\n' "$entry" >&2; exit 1; }
    done
    if grep -E '(^test/|TestMain\.class$|TestSupport\.class$)' "$work_dir/entries.txt"; then
        printf '%s\n' 'Packaged JAR contains test classes.' >&2
        exit 1
    fi
    printf 'Verified %s\n' "$jar_path"
fi
