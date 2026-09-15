# v4_modify_module_toplugin

This stage pluginizes the `v3` VOICE module.

The business core stays the same as `v1` to `v3`, but the deployment mode changes:

- `v3` is a built-in style JAR placed in this repo's `dependency-egps`
- `v4` is a plugin JAR placed in `~/.egps2/config/plugin`
- `v4` adds a JAR-root `eGPS2.plugin.properties` with `launchClass=plugin.PeptidePropertyVoicePlugin`

## Why `v4` Uses a Separate Plugin Entry Class

This repo already keeps `v3` as a built-in VOICE example. To avoid classpath/plugin duplication problems during local testing, `v4` uses its own plugin entry package:

- `plugin.PeptidePropertyVoicePlugin`
- `plugin.PeptidePropertyPluginExecution`

The visible tab name still stays `Peptide Property VOICE`.

## Requirements

- Java 25
- Windows: PowerShell 7.3 or later (`pwsh`); run the PowerShell commands from this directory
- Linux/macOS: Bash (call it from Bash or Zsh); no PowerShell dependency
- sibling host classes at `<repo-root>/../egps-shell/out/production/egps-shell`
- sibling host dependencies at `<repo-root>/../egps-shell/dependency-egps`
- writable plugin directory, defaulting to `$HOME/.egps2/config/plugin`

Build the host first using the [egps-shell instructions](../../egps-shell/README.md#build-from-source). Its IDEA output name matches the repository name, `egps-shell`. The running host resolves its plugin directory from Java's `user.home`; pass `-PluginInstallDir` if that differs from PowerShell's home. Existing output and installed JARs are moved to `../output/build-backups` and recorded in `../AGENTS.md` before replacement.

## Main Classes

- `plugin.PeptidePropertyVoicePlugin`
- `plugin.PeptidePropertyPluginExecution`
- `core.PeptidePropertyService`

## Compile

On Linux/macOS, from the repository root, use `bash build.sh v4 compile`, `bash build.sh v4 test`, and `bash build.sh v4 verify --plugin-install-dir /path/to/test/plugin`. `package` and `verify` accept `--jar-name NAME` and `--plugin-install-dir DIR`; the default install directory is the shell user's `$HOME/.egps2/config/plugin`. The commands below use Windows PowerShell.

```powershell
pwsh ./compile.ps1
```

## Run Tests

```powershell
pwsh ./run_tests.ps1
```

## Package And Install

```powershell
pwsh ./package.ps1
```

This creates and installs:

- `./dist/my_tutorial_v4_plugin.jar`
- `$HOME/.egps2/config/plugin/my_tutorial_v4_plugin.jar`

If the project needs a different plugin artifact name:

```powershell
pwsh ./package.ps1 -JarName my_custom_plugin.jar
```

## Verify The Packaged Plugin

```powershell
pwsh ./verify_package.ps1
```

The verification script checks:

- the local plugin JAR exists
- the installed plugin JAR exists
- its SHA-256 hash matches the packaged JAR
- `eGPS2.plugin.properties` is at the JAR root
- `launchClass=plugin.PeptidePropertyVoicePlugin`
- runtime classes are present
- tutorial test classes are absent

Verification rebuilds and installs the plugin. For an isolated check, select a temporary directory explicitly:

```powershell
$pluginCheckDir = Join-Path ([System.IO.Path]::GetTempPath()) ('egps-plugin-check-' + [guid]::NewGuid())
pwsh ./verify_package.ps1 -PluginInstallDir $pluginCheckDir
```

The current host parses only `launchClass` and `dependentJars` (semicolon-separated). Other properties in the sample are descriptive metadata, not runtime version checks. The entry class must implement `IModuleLoader` and have a public no-argument constructor; `TabModuleFaceOfVoice` supplies the interface through inheritance.

## Built-in vs Plugin Placement

- built-in module JARs for this repo go to `./dependency-egps`
- plugin JARs for eGPS go to the host user's `~/.egps2/config/plugin`

After packaging, start eGPS normally and inspect the plugin-loaded module list or plugin menu to open `Peptide Property VOICE`.
