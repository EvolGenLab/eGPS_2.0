# Plugin Properties And Layout

The deployable JAR must contain `eGPS2.plugin.properties` at the JAR root.

## Minimum Required Property

```properties
launchClass=your.package.YourPluginEntry
```

`launchClass` must point to a concrete class in the JAR that can be loaded by eGPS as a plugin entry. The class must:

- implement `IModuleLoader` or extend `FastBaseTemplate`
- have a public no-argument constructor
- exist inside the JAR

VOICE base classes such as `TabModuleFaceOfVoice` typically implement `IModuleLoader` internally, so a VOICE subclass can be used directly as `launchClass` without a separate loader.

## Common Optional Metadata

```properties
pluginName=Your Plugin Name
version=1.0.0
author=Your Name
description=Short plugin summary
```

These fields are descriptive only: the current `PluginProperty` parser reads exactly `launchClass` and `dependentJars`. It does not read the metadata above or enforce compatibility using `version`. The module's `getVersion()` supplies its runtime module version. See the [plugin properties reference](../../../../egps-shell/manuals/module_plugin_course/05_eGPS2.plugin.properties.md) and `egps-shell/src/egps2/plugin/manager/PluginProperty.java` for current behavior.

## Optional Dependent Jars

```properties
dependentJars=extra-a.jar;extra-b.jar
```

Only list plugin-specific jars that must sit next to the main plugin JAR in the plugin directory.

## JAR Layout Rules

- put `eGPS2.plugin.properties` at the JAR root
- include runtime classes and runtime resources
- exclude tests, scratch mains, and temporary tooling
- keep package names consistent with `launchClass`

## Installation Directory

Install the final plugin JAR into:

```text
~/.egps2/config/plugin
```

Here `~` means the running JVM's `user.home`, not necessarily the shell account's home. In this tutorial, v4 defaults to PowerShell's `$HOME` and accepts `-PluginInstallDir` for an explicit target. Both packaging and package verification install a copy; use a temporary target for isolated checks.

## Common Mistakes

- **Empty or invalid `launchClass`**: the plugin cannot load without a valid, fully qualified class name. Use the full package path (e.g., `com.example.MyPlugin`), not just the simple class name.
- **Old property format**: formats such as `location.IModuleLoader.class:...` are obsolete. Use the current `launchClass=...` format.
- **Wrong `dependentJars` delimiter**: use semicolons (`;`), not commas.
- **Encoding**: the file must be UTF-8.
