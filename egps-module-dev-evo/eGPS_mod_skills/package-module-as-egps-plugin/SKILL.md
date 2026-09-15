---
name: package-module-as-egps-plugin
description: Use when an existing standalone app, built-in module, or VOICE module needs to be turned into an eGPS plugin jar and installed through the plugin directory.
---

# Package Module As eGPS Plugin

This skill guides pluginization of an existing Java module for eGPS. It is generic across standalone apps, builtin modules, and VOICE modules. It does not assume one source shape up front.

## When to Use

- The user wants a deployable plugin JAR for eGPS.
- The starting point may be a standalone app, a builtin `IModuleLoader` module, a VOICE module, or a `FastBaseTemplate` tool.
- The work includes `eGPS2.plugin.properties`, plugin packaging, and installation into the eGPS plugin directory.

Do not use this skill when the user only needs a built-in `dependency-egps` JAR.

## Read These Files

- Read [references/route-selection-by-module-type.md](references/route-selection-by-module-type.md) before choosing the pluginization path.
- Read [references/plugin-properties-and-layout.md](references/plugin-properties-and-layout.md) before creating the JAR structure.
- Read [references/packaging-install-and-verification.md](references/packaging-install-and-verification.md) before claiming the plugin is complete.
- Read [../adjust-itools-to-builtin-module/references/egps-module-system-overview.md](../adjust-itools-to-builtin-module/references/egps-module-system-overview.md) for background on `IModuleLoader`, `ModuleFace`, and module discovery.

## Workflow

1. Inspect the target project and identify the reusable business core, the current entry class shape, and the current packaging path.
2. Choose the pluginization route from project evidence:
   - `FastBaseTemplate` plugin-style module: usually package directly
   - builtin `IModuleLoader` or VOICE module: package directly unless classpath coexistence or deployment isolation requires a dedicated plugin entry class
   - standalone app only: wrap the reusable core or panel in a plugin entry class
3. Ask the user for the plugin JAR name if local conventions do not already define one.
4. Keep business logic reusable and host-agnostic. Plugin work should focus on entrypoints, metadata, packaging, and installation.
5. Add a JAR-root `eGPS2.plugin.properties` with the real `launchClass`. Add metadata fields when helpful, but do not confuse them with the runtime acceptance gate.
6. Package only runtime classes and resources. Keep tutorial tests and scratch code out of the deployable JAR.
7. Install the plugin JAR into the actual plugin directory, then verify the JAR structure and installed copy before claiming success.

## Non-Negotiables

- Do not assume every module should be rewritten as `FastBaseTemplate`.
- Do not silently invent a plugin artifact name when the project has no naming convention.
- Do not leave `launchClass` ambiguous or inconsistent with the packaged classes.
- Do not claim pluginization is complete from compilation alone.
