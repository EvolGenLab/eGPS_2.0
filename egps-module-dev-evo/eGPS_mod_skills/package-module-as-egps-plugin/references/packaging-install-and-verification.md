# Packaging, Installation, And Verification

Use a packaging flow that proves the plugin can actually be deployed, not only compiled.

## Packaging Checklist

- compile against the real eGPS host classes and dependency jars
- package runtime classes only
- copy or generate `eGPS2.plugin.properties` into the packaging root
- create the plugin JAR with the agreed artifact name
- install the JAR in the host JVM user's `~/.egps2/config/plugin`, preserving any existing copy according to project data rules; this tutorial moves old output to `output/build-backups` and logs moves in `AGENTS.md`

## Verification Checklist

- confirm the local packaged JAR exists
- confirm the installed plugin copy exists
- compare its hash with the packaged JAR; existence alone does not prove the installed copy is current
- list JAR entries and verify:
  - `eGPS2.plugin.properties` is present at the root
  - the `launchClass` target class is present
  - core runtime classes are present
  - test classes are absent
- inspect the extracted `eGPS2.plugin.properties` and verify the real `launchClass`
- if the project includes runtime examples or parameter registration, run them before packaging claims

## When To Add A Dedicated Plugin Entry Class

Add one when:

- the same module also exists as a built-in JAR on the classpath
- duplicate loader class names could cause discovery conflicts
- plugin deployment needs a narrower wrapper than the built-in or standalone entrypoint

## Final Acceptance

A plugin is only finished when:

- the JAR is packaged correctly
- the installed copy is in the real plugin directory
- the metadata points to a real loadable class
- the module behavior still works after pluginization

Report isolated installation checks separately from an actual GUI load. The tutorial's `verify_package.ps1` rebuilds and installs; pass `-PluginInstallDir` to select a temporary target when testing the packaging flow.
