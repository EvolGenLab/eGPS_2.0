# eGPS Module System Overview

This reference summarizes the core interfaces, deployment modes, and discovery mechanism of the eGPS module system. Check the current `egps-shell` source when a historical manual disagrees. In this sibling-checkout layout, see [module interfaces](../../../../egps-shell/docs/class_reference_and_usage/understanding_module_interfaces.md) and [discovery rules](../../../../egps-shell/docs/module&pluginSystem/module_discovery_exclusion_rules.md).

## Core Interfaces

### `IModuleLoader`

The central contract for a module loader. Every module that participates in the eGPS shell implements this interface. Responsibilities:

- declare module metadata (name, category, description, version)
- construct the module's UI face (`ModuleFace`)
- provide the entry point for module discovery and activation

`IModuleLoader` extends `ICategory`, `IHelp`, and the base library's `top.signature.IModuleSignature`. It requires `getVersion()`; a concrete inherited implementation is sufficient. `IndependentModuleLoader` is a naming convention, not a required class name. Discovery/loading needs a concrete entry with a public no-argument constructor.

`ModuleVersion` stores major, minor, and patch numbers. The current `EGPSProperties.MAINFRAME_CORE_VERSION` is `0.0.1`; custom modules should use their own version. This value is not the application release number or the JAR name, and the plugin loader does not use it as a compatibility gate.

### `ModuleFace`

The main UI base class for GUI modules. A `ModuleFace` subclass is responsible for the hosted user interface — it handles user interaction, not business logic. The loader creates the face; the shell hosts it.

### `FastBaseTemplate`

A convenience base class that carries more of the shell behavior for simpler modules. It supports both plugin and built-in development. In plugin JARs, a `FastBaseTemplate` subclass can serve as the plugin entry class.

## Two Deployment Modes

The key architectural decision is a unified module contract: all modules follow the same interface, and the deployment mode changes how they enter the shell, not the module identity itself.

### Plugin mode

- External JARs placed under `~/.egps2/config/plugin/`
- Entry class declared via `eGPS2.plugin.properties` (`launchClass`)
- Custom class-loading behavior is involved
- Direct plugin-menu loading path exists

### Built-in mode

- JARs available on the runtime classpath, commonly under `dependency-egps/`
- Treated as classpath modules
- Does not rely on plugin-entry parsing

## Module Discovery

`ModuleDiscoveryService` scans modules from two sources:

1. The runtime classpath
2. Plugin JARs under `~/.egps2/config/plugin/`

Discovery flow:

1. Scan runtime sources
2. Filter out non-module or infrastructure classes
3. Merge results with the loading config
4. Expose active loaders separately from the broader known-module set

Discovery does not equal activation — the shell maintains an active-loader set that determines which modules are actually presented.

New discoveries are disabled by default until enabled in the module manager. Interfaces, abstract classes, dockable VOICE subtabs, and template infrastructure are filtered; the current filter does not exclude all core modules. The plugin-menu loading path separately reads `launchClass` from the plugin properties.
