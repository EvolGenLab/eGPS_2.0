# Route Selection By Module Type

Choose the lightest route that preserves the existing module shape.

## Standalone App

Use this route when the project only has CLI, GUI, or custom startup code.

- keep the business core reusable
- remove or bypass standalone-only startup inside the plugin path
- add a plugin entry class that implements `IModuleLoader` or extends `FastBaseTemplate`
- reuse the existing service or panel instead of rewriting the domain logic

## Built-in `IModuleLoader` Module

Use this route when the project already exposes an eGPS module loader.

- package the runtime classes directly if the existing loader can safely act as the plugin `launchClass`
- add a dedicated plugin entry class when the built-in artifact will coexist on the classpath and duplicate loader names would be risky
- keep the visible tab name stable unless the user wants a product rename

## VOICE Module

Use this route when the project already has `TabModuleFaceOfVoice`, `DockableTabModuleFaceOfVoice`, or `AbstractGuiBaseVoiceFeaturedPanel` integration.

- keep the VOICE parameter registration and examples
- package the VOICE runtime classes directly when the module class is already a valid plugin launch target
- add a plugin-specific wrapper or entry class when plugin deployment must coexist with a built-in tutorial JAR or another classpath variant

Only a concrete `IModuleLoader` with a public no-argument constructor is a direct launch target. `AbstractGuiBaseVoiceFeaturedPanel` does not implement that contract, and dockable subtabs require a parent and are excluded from ordinary discovery. Package these forms behind an appropriate top-level loader rather than assuming every VOICE class can be used as `launchClass`.

## `FastBaseTemplate`

Use this route when the module is already shaped like a direct plugin.

- package it directly
- make sure the class has a public no-arg constructor
- point `launchClass` at that concrete class

## Decision Checks

- If the current entry class already satisfies plugin loading and deployment isolation is not a concern, package directly.
- If deployment will coexist with a built-in or tutorial classpath version, prefer a distinct plugin entry class.
- If only the business core exists, add the thinnest plugin wrapper that exposes the module cleanly.
