# Packaging And Debug Validation

Use this reference when preparing a builtin module for launcher discovery.

## Compile Expectations

- Compile against the jars the host exposes, commonly through `dependency-egps/*`.
- Keep the runtime classpath separate from tutorial tests.
- If the project uses local scripts, make sure packaging and verification commands are explicit and repeatable.
- In this tutorial, v2 uses root `dependency-egps`; v3/v4 use sibling `egps-shell/out/production/egps-shell` plus `egps-shell/dependency-egps`. The source repository and IDEA output share the name `egps-shell`. Prepare matching runtime JARs for debug startup; do not assume a sibling compile output updates them.

## Packaging Expectations

- Create a runtime JAR that contains builtin integration classes, reused core classes, and any runtime resources.
- Exclude test classes unless the host explicitly needs them, which is uncommon.
- Deploy the JAR into the directory the debug launcher includes on its classpath.

## Debug Validation

1. Rebuild the module from source.
2. Recreate the runtime JAR.
3. Confirm the deployed JAR exists in the expected dependency directory.
4. Start the debug launcher used by the local project.
5. Verify the builtin module is discoverable through normal module scanning.
6. Enable newly discovered modules in the module manager and verify opening the module; discovery alone is not activation.

## Acceptance Standard

The packaging step is only half the proof. The full proof is:

- the code compiles
- the JAR is deployed
- the launcher starts
- the module is discoverable and loadable

## Common Failure Modes

- Host APIs imported directly into the core layer
- Missing runtime classes in the packaged JAR
- Tests accidentally packaged into the deployable artifact
- JAR copied to the wrong dependency directory
- Launcher starts, but module metadata or discovery wiring is incomplete
