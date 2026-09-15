# v3_using_voice_run_module

This stage adapts the same calculator into a VOICE module.

It keeps the same biological behavior as `v1`, but changes the interaction model to:

- `TabModuleFaceOfVoice` for full-module VOICE integration
- parameter-text input instead of a dedicated standalone GUI workflow
- console-style execution output

## Why This Stage Uses `TabModuleFaceOfVoice`

eGPS exposes more than one VOICE integration form. This tutorial keeps `v3` focused on the full-module case, so the implementation uses `TabModuleFaceOfVoice`.

The other common VOICE forms are:

- `DockableTabModuleFaceOfVoice`: use this when the VOICE tool is a subtab attached to an existing computational module
- `AbstractGuiBaseVoiceFeaturedPanel`: use this when an existing GUI panel needs VOICE parameter parsing and execution support, but the panel is not itself the module loader

This repository does not try to show all three forms in one stage. It uses one concrete `TabModuleFaceOfVoice` example and leaves the cross-form selection logic to the companion skill.

## Requirements

- Java 25
- Windows: PowerShell 7.3 or later (`pwsh`); run the PowerShell commands from this directory
- Linux/macOS: Bash (call it from Bash or Zsh); no PowerShell dependency
- sibling host classes at `<repo-root>/../egps-shell/out/production/egps-shell`
- sibling host dependencies at `<repo-root>/../egps-shell/dependency-egps`

Build the host first using the [egps-shell instructions](../../egps-shell/README.md#build-from-source). The IDEA output name matches the repository name, `egps-shell`. Local debug startup also needs matching host/runtime JARs in `<repo-root>/dependency-egps`. Existing output is moved to `../output/build-backups` and recorded in `../AGENTS.md` before replacement.

## Main Classes

- `voice.PeptidePropertyVoiceModule`
- `voice.PeptidePropertyVoiceExecution`

## VOICE Examples

The module exposes two curated VOICE examples inside the module itself:

```text
### Module name: Peptide Property VOICE # See the right question label for help.###
# Supported values: mw, gravy
$algorithm.id=mw

# Input amino-acid sequence.
$sequence=MKWVTFISLLFLFSSAYS
```

```text
### Module name: Peptide Property VOICE # See the right question label for help.###
# Supported values: mw, gravy
$algorithm.id=gravy

# Input amino-acid sequence.
$sequence=VVVV
```

Expected execution output is a compact console-style result, for example:

```text
> Peptide Property VOICE execution finished.
> Algorithm: Molecular Weight | Length: 4 aa | Value: 0.44 kDa
```

## Compile

On Linux/macOS, from the repository root, use `bash build.sh v3 compile`, `bash build.sh v3 test`, and `bash build.sh v3 verify`. For a custom artifact name, add `--jar-name my_custom_voice_module.jar`. The commands below use Windows PowerShell.

```powershell
pwsh ./compile.ps1
```

## Run Tests

```powershell
pwsh ./run_tests.ps1
```

## Package

By default, packaging writes a deployable JAR into this repository's root `dependency-egps` directory for the [cross-platform debug command](../README.md#package-and-debug-start-v2) (or the optional Windows `.bat` launcher):

```powershell
pwsh ./package.ps1
```

This creates:

- `../dependency-egps/my_tutorial_v3.jar`

If you want a different artifact name:

```powershell
pwsh ./package.ps1 -JarName my_custom_voice_module.jar
```

To rebuild the JAR and verify its contents (this command writes the deployment JAR):

```powershell
pwsh ./verify_package.ps1
```

## Current Boundary

This stage now covers a packageable VOICE module plus automated verification.

- it compiles against the sibling eGPS host project
- discovery does not automatically activate it; enable newly discovered modules in the host's module manager
- it verifies algorithm behavior, parameter registration, curated examples, VOICE execution, and packaged JAR contents
- it packages a deployable JAR into this repository's root `dependency-egps` directory
- it does not cover pluginization in this stage
