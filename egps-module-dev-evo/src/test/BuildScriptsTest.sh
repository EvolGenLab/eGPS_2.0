#!/usr/bin/env bash
set -euo pipefail

repo_root=$(CDPATH= cd -- "$(dirname "$0")/../.." && pwd)
fixture_root=$(mktemp -d "${TMPDIR:-/tmp}/egps build test.XXXXXX")
fixture_repo="$fixture_root/tutorial"
fixture_stage="$fixture_repo/v2_adjusted_adapted_to_eGPS"
mkdir -p "$fixture_stage" "$fixture_repo/dependency-egps"
printf '\n- %s Bash verification fixture: %s; copied build.sh and v1 sources, retained outputs and failure logs; moves recorded in fixture AGENTS.md.\n' "$(date -u +%FT%TZ)" "$fixture_root" >> "$repo_root/AGENTS.md"
cp "$repo_root/build.sh" "$fixture_repo/build.sh"
cp -R "$repo_root/v1_independent_bio_module/src" "$fixture_stage/src"

bash "$fixture_repo/build.sh" v2 compile
[[ -f "$fixture_stage/out/cli/PeptidePropertyCli.class" ]] || { printf '%s\n' 'Missing compiled CLI class.' >&2; exit 1; }
printf '%s\n' '[PASS] Bash compilation handles paths containing spaces'

if bash "$fixture_repo/build.sh" v3 compile > "$fixture_root/missing-host.log" 2>&1; then
    printf '%s\n' 'Missing host directory should stop compilation.' >&2
    exit 1
fi
grep -F 'Missing eGPS host classes:' "$fixture_root/missing-host.log" > /dev/null
printf '%s\n' '[PASS] Missing host directory is reported'

printf '\n- %s verification: move %s/src/core to %s/preserved-core to provoke unresolved Java imports.\n' "$(date -u +%FT%TZ)" "$fixture_stage" "$fixture_root" >> "$fixture_repo/AGENTS.md"
mv "$fixture_stage/src/core" "$fixture_root/preserved-core"
if bash "$fixture_repo/build.sh" v2 compile > "$fixture_root/compiler-failure.log" 2>&1; then
    printf '%s\n' 'Failed javac process should stop the build.' >&2
    exit 1
fi
grep -F 'PeptidePropertyService' "$fixture_root/compiler-failure.log" > /dev/null
if grep -F 'Compiled v2' "$fixture_root/compiler-failure.log"; then
    printf '%s\n' 'Failed compilation printed a success message.' >&2
    exit 1
fi
printf '%s\n' '[PASS] Native compilation failure propagates to the caller'
printf 'Build script checks passed; retained fixtures: %s\n' "$fixture_root"
