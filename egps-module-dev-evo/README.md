[中文说明](README_zh.md)

# egps-module-dev-evo

`egps-module-dev-evo` is an educational repository that shows how the same peptide and protein property calculator can evolve through four implementation styles inside the eGPS ecosystem.

This repository also follows the current AI-assisted development trend by adding developer-facing skills. The examples here were developed with Codex on Windows, but the skills themselves are also reusable in Claude Code and OpenCode.

The goal is not to build four unrelated demos. The goal is to keep one biological use case stable while changing the integration mode:

- `v1_independent_bio_module`: standalone Java 25 CLI + Swing program
- `v2_adjusted_adapted_to_eGPS`: native eGPS module using `IModuleLoader` + `ModuleFace`
- `v3_using_voice_run_module`: VOICE-based eGPS module using `TabModuleFaceOfVoice`
- `v4_modify_module_toplugin`: pluginized eGPS module installed through `~/.egps2/config/plugin`

## Biological Application Scenario

Peptide and protein sequences are common inputs in bioinformatics. Before a larger analysis, researchers often need a quick estimate of basic sequence properties, such as molecular weight or whether a sequence is overall hydrophilic or hydrophobic.

This repository keeps one small but realistic biological task across all four stages: accept a peptide or protein sequence made from the 20 canonical amino acids and calculate:

- Molecular weight: estimate the sequence mass from its residues and report it in kDa.
- GRAVY hydrophobicity: calculate the sequence's average hydrophobicity using the Kyte-Doolittle index.

The implementation trims whitespace, normalizes input to uppercase, and rejects non-canonical amino-acid characters. The same business rules can therefore be reused by the CLI, Swing panel, VOICE parameter interface, and plugin entrypoint without depending on one particular UI.

This example is not intended to replace a complete protein-analysis workflow. Its teaching purpose is to show how a defined biological question can become an independent tool, enter eGPS as a module, and finally become a reusable desktop feature through VOICE and plugin integration.

## Repository Layout

### `v1_independent_bio_module`

Baseline implementation with no eGPS dependency.

- CLI entry for direct calculations
- Swing GUI entry for interactive use
- plain `main`-based verification programs

See [v1_independent_bio_module/README.md](v1_independent_bio_module/README.md) for the standalone commands.

### `v2_adjusted_adapted_to_eGPS`

Native eGPS module adaptation of the same calculator.

- business logic remains the same as `v1`
- integration switches to `IModuleLoader` + `ModuleFace`
- includes local PowerShell compile and test scripts

See [v2_adjusted_adapted_to_eGPS/README.md](v2_adjusted_adapted_to_eGPS/README.md).

### `v3_using_voice_run_module`

VOICE-based adaptation of the same calculator.

- business logic remains the same as `v1`
- this repo uses `TabModuleFaceOfVoice` as the full-module VOICE example
- eGPS also provides `DockableTabModuleFaceOfVoice` and `AbstractGuiBaseVoiceFeaturedPanel` for other VOICE contexts
- interaction switches to parameter-driven VOICE execution
- includes local PowerShell compile and test scripts

See [v3_using_voice_run_module/README.md](v3_using_voice_run_module/README.md).

### `v4_modify_module_toplugin`

Pluginized adaptation of the same VOICE calculator.

- business logic remains the same as `v1`
- packaging switches from built-in deployment to plugin deployment
- the packaged JAR includes `eGPS2.plugin.properties`
- packaging installs to the current user's `.egps2/config/plugin` directory

See [v4_modify_module_toplugin/README.md](v4_modify_module_toplugin/README.md).

## Local Dependency Assumptions

`v2` builds and packages against this repository's root `dependency-egps` directory, which must contain the runtime shell JARs used by the debug launcher.

`v3` compiles against `../egps-shell/out/production/egps-shell` and `../egps-shell/dependency-egps`, then packages into this repository's root `dependency-egps` for local built-in testing. The IDEA output name matches the source repository name, `egps-shell`.

`v4` uses the same sibling `egps-shell` compile-time layout, but installs into `$HOME/.egps2/config/plugin` by default. The host resolves this directory from Java's `user.home`; when these homes differ, pass `-PluginInstallDir` explicitly.

Use native JDK 25. On Windows, use PowerShell 7.3 or later (`pwsh`), not Windows PowerShell 5.1. On Linux/macOS, use `bash build.sh`; PowerShell is not required. Prepare matching host classes and dependency JARs before running the scripts; a fresh clone does not include the ignored host dependencies. See the [host build instructions](../egps-shell/README.md#build-from-source) and [base library](../egps-base/README.md). Built-in deployment also requires matching runtime JARs in this repository's `dependency-egps`.

Invoke `bash build.sh` from Bash or Zsh on Linux/macOS (including macOS's bundled Bash 3.2). In WSL, use the Bash entry with Linux Java. Scripts use the appropriate Java classpath separator. GUI checks require a graphical desktop. The `.bat` launcher is an optional Windows convenience; the Java startup command below is platform-independent.

Scripts stop when native Java commands fail. Existing class output and JARs are moved to `output/build-backups` before replacement, with moves recorded in `AGENTS.md`.

## Quick Start

### Linux / macOS (Bash or Zsh)

Run from the repository root:

```bash
bash build.sh v1 compile
for stage in v1 v2 v3 v4; do bash build.sh "$stage" test; done
bash build.sh v2 verify
bash build.sh v3 verify
plugin_check_dir=$(mktemp -d)
bash build.sh v4 verify --plugin-install-dir "$plugin_check_dir"
java -cp "dependency-egps/*" "@eGPS2.args" egps2.Launcher4Dev
```

`compile` builds all stage sources; `test` also runs existing checks (v1 includes CLI and headless rendering); `package` builds runtime classes and deploys the JAR; `verify` also checks its contents. v1 supports only `compile` and `test`. v3/v4 accept `--jar-name NAME`; v4 accepts `--plugin-install-dir DIR`. To install v4 for the actual host user, run `bash build.sh v4 package`; its default target is `$HOME/.egps2/config/plugin`. `verify` writes artifacts and v4 installs a copy. The Windows commands follow.

### Run the standalone baseline

Follow the commands in [v1_independent_bio_module/README.md](v1_independent_bio_module/README.md).

### Compile and test `v2`

```powershell
pwsh ./v2_adjusted_adapted_to_eGPS/compile.ps1
pwsh ./v2_adjusted_adapted_to_eGPS/run_tests.ps1
```

### Package and debug-start `v2`

```powershell
pwsh ./v2_adjusted_adapted_to_eGPS/package.ps1
java -cp "dependency-egps/*" "@eGPS2.args" egps2.Launcher4Dev
```

This creates `dependency-egps/my_tutorial_v2.jar`. The launcher discovers it through classpath scanning; discovery does not automatically open the module. Enable a newly discovered module in the module manager or launch its loader explicitly.

### Compile and test `v3`

```powershell
pwsh ./v3_using_voice_run_module/compile.ps1
pwsh ./v3_using_voice_run_module/run_tests.ps1
```

### Package `v3`

```powershell
pwsh ./v3_using_voice_run_module/package.ps1
```

This creates `dependency-egps/my_tutorial_v3.jar` by default. You can override the name with `-JarName`.

### Compile and test `v4`

```powershell
pwsh ./v4_modify_module_toplugin/compile.ps1
pwsh ./v4_modify_module_toplugin/run_tests.ps1
```

### Package and install `v4`

```powershell
pwsh ./v4_modify_module_toplugin/package.ps1
```

This creates `v4_modify_module_toplugin/dist/my_tutorial_v4_plugin.jar` and installs the same JAR into `$HOME/.egps2/config/plugin`.

For an isolated installation check, both `package.ps1` and `verify_package.ps1` accept `-PluginInstallDir`. The verification script rebuilds and installs the plugin, then checks its contents and the installed copy's hash; it is not read-only.

## Historical Development Record

The following records describe the original tutorial development. GUI launches, installed files, and packaged artifacts listed here are historical observations, not evidence that a fresh checkout has been verified against today's host. Use the commands above for current verification; Windows user paths below identify the original development machine.

- The root bilingual README pair has been created, with cross-links at the top.
- `v1` has been kept as an independent module and its standalone GUI was actually launched for confirmation.
- `v2` has been completed as a builtin module adaptation, with the packaged artifact `dependency-egps/my_tutorial_v2.jar`.
- The builtin debug-start flow for `v2` has been verified with this repository's `start_debug_noJRE.bat`.
- `v3` has been completed as the VOICE module stage, and this tutorial uses `TabModuleFaceOfVoice` as the concrete full-module example.
- `v3` builtin packaging has been completed with the artifact `dependency-egps/my_tutorial_v3.jar`.
- `v4` has been completed as the pluginization stage, using the `v3` VOICE module as the concrete plugin source example.
- `v4` plugin packaging and installation have been completed with `v4_modify_module_toplugin/dist/my_tutorial_v4_plugin.jar`, and the installed copy is `C:\Users\yudal\.egps2\config\plugin\my_tutorial_v4_plugin.jar`.
- Four generic skills have been added to cover standalone development, builtin adaptation, VOICE adaptation, and plugin packaging.

The current skill set in this repository is:

- `code-independent-egps-module`
- `adjust-itools-to-builtin-module`
- `adapt-to-voice-module`
- `package-module-as-egps-plugin`

## What Changed Across the Four Stages

### Stable domain behavior

All four stages keep the same peptide property calculations:

- molecular weight (`mw`)
- GRAVY hydrophobicity (`gravy`)
- identical residue normalization and validation rules

### Changed integration style

- `v1`: independent application with its own CLI and Swing window
- `v2`: eGPS host module with module loader metadata and a `ModuleFace` panel
- `v3`: full VOICE module example with parameter text input, console-style execution output, and packageable host deployment
- `v4`: pluginized VOICE module with `eGPS2.plugin.properties` and user-plugin-directory deployment

## Available Verification

On 2026-09-07, stage tests and v2/v3/v4 packaging checks passed with native Linux JDK 25 via Bash and Windows JDK 25 via PowerShell 7.6.3. Both script checks passed for paths containing spaces, missing hosts, and compiler failures. Plugin copies were checked in isolated directories. macOS and full host GUI loading were not exercised; the Bash entry avoids features newer than macOS's Bash 3.2.

The stage-local checks cover the following areas. Their presence does not imply they have passed in the current environment:

- algorithm correctness
- module metadata wiring
- module execution flow
- headless rendering for the `v2` module panel
- VOICE parameter registration, curated examples, execution, and packaged JAR verification for `v3`
- plugin packaging, plugin metadata, installation, and packaged JAR verification for `v4`

Run `bash src/test/BuildScriptsTest.sh` on Linux/macOS or `pwsh ./src/test/BuildScriptsTest.ps1` on Windows from the repository root to check compilation under a path containing spaces, missing-host diagnostics, and native compiler failure propagation. The PowerShell check also runs the standalone algorithm, CLI, and headless rendering checks in a temporary directory. Expected compiler errors are printed during its failure test; a passing run ends with `Build script checks passed`. Fixtures are retained and recorded in `AGENTS.md`.
