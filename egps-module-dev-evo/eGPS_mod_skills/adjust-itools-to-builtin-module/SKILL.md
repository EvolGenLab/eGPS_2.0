---
name: adjust-itools-to-builtin-module
description: Use when a standalone Java module already exists and needs to be adapted into a built-in eGPS module using the normal loader and ModuleFace integration style.
---

# Adjust iTools To Builtin Module

This skill adapts an independently runnable tool into a builtin eGPS module. It corresponds to the user label `adjust_itoolsTo_builtin_module`. The current shell's iTools menu lists configured host modules; appearing there does not mean a tool runs outside the host.

## When to Use

- The user already has a standalone Java module.
- The module may have been created with the standalone-first skill or built independently.
- The target is a builtin eGPS module discovered through normal module loading.
- The preferred integration style is `IModuleLoader` plus `ModuleFace`.

Do not use this skill for greenfield standalone development. Build or stabilize the independent module first.

## Read These Files

- Read [references/standalone-to-builtin-map.md](references/standalone-to-builtin-map.md) before changing structure or introducing host-facing classes.
- Read [references/packaging-and-debug-validation.md](references/packaging-and-debug-validation.md) before packaging or claiming launcher-level success.
- Read [references/egps-module-system-overview.md](references/egps-module-system-overview.md) for background on `IModuleLoader`, `ModuleFace`, and module discovery.

## Workflow

1. Audit the existing standalone module. Identify which parts are pure business logic, which parts are entrypoints, and which parts are UI glue.
2. Preserve or minimally refactor the core logic so the adaptation focuses on integration instead of rewriting domain behavior.
3. Add a builtin integration layer:
   - implement `IModuleLoader` for metadata, tab naming, versioning, and face construction
   - implement a `ModuleFace` subclass for the hosted UI
4. Reuse the existing service layer inside the hosted face. Do not duplicate calculations just to satisfy the host API.
5. Keep standalone verification when it is still useful, then add builtin-focused checks for construction, integration, and packaging.
6. Package runtime classes and resources into a classpath-discoverable JAR and deploy it where the debug launcher expects builtin dependencies.

## Non-Negotiables

- Business logic remains separable from host integration.
- Host-specific code should stay in a clear module or integration layer.
- Packaging should include runtime classes and resources, not tutorial tests.
- Success is not "the jar exists"; success is "the launcher can discover and load the module".
