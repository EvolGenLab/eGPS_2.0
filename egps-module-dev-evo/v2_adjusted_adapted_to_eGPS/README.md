# v2_adjusted_adapted_to_eGPS

This stage adapts the peptide and protein property calculator into a native eGPS module.

It keeps the same biological behavior as `v1`, but changes the host integration style to:

- `IModuleLoader` for module metadata and entry
- `ModuleFace` for the visual panel

## Requirements

- Java 25
- Windows: PowerShell 7.3 or later (`pwsh`); run the PowerShell commands from this directory
- Linux/macOS: Bash (call it from Bash or Zsh); no PowerShell dependency
- root `dependency-egps` directory in the current repository

Prepare matching `egps-shell`, `egps-base`, and third-party JARs in that directory. The scripts do not build the host or download dependencies. Existing build output is moved to `../output/build-backups` and recorded in `../AGENTS.md` before replacement.

## Main Classes

- `module.PeptidePropertyModuleLoader`
- `module.PeptidePropertyModuleFace`

## Compile

On Linux/macOS, from the repository root, use `bash build.sh v2 compile`, `bash build.sh v2 test`, and `bash build.sh v2 verify`. The last command rebuilds, deploys, and checks the JAR. The commands below use Windows PowerShell.

```powershell
pwsh ./compile.ps1
```

## Package for Debug Startup

```powershell
pwsh ./package.ps1
```

This generates:

- `dependency-egps/my_tutorial_v2.jar`

## Run Tests

```powershell
pwsh ./run_tests.ps1
```

## Start the Shell

After packaging, start the current debug launcher from the repo root:

```powershell
java -cp "dependency-egps/*" "@eGPS2.args" egps2.Launcher4Dev
```

The shell scans `dependency-egps/*` on the classpath and discovers `module.PeptidePropertyModuleLoader`. Newly discovered modules are not enabled automatically; use the module manager to enable the module. To check JAR contents after packaging, run `pwsh ./verify_package.ps1` from this stage directory.
