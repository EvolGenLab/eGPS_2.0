---
name: code-independent-egps-module
description: Use when a user wants a new Java module to work independently first, while optionally reusing jars from dependency-egps before any eGPS host integration.
---

# Code Independent eGPS Module

This skill guides creation of a standalone Java module that proves its value before any builtin eGPS integration. It corresponds to the user label `code_independent_egps_module`.

## When to Use

- The user wants a module that can compile and run directly.
- The module may reuse jars from `dependency-egps`.
- The user may add extra third-party or local dependencies.
- eGPS builtin or VOICE integration is a later step, not the current deliverable.

Do not use this skill when the user already wants a builtin module shape or a VOICE-specific module.

## Read These Files

- Read [references/standalone-module-shape.md](references/standalone-module-shape.md) before deciding boundaries, entrypoints, or dependency layout.
- Read [references/verification-checklist.md](references/verification-checklist.md) before claiming the module is complete or runnable.

## Workflow

1. Inspect the target project and identify the business core, desired entry path, and available dependencies.
2. Keep the business logic host-agnostic. Separate calculation or processing code from startup, UI, CLI, and packaging concerns.
3. Build at least one independent entry path. Default to CLI for the lowest friction; add GUI only when it materially helps the module.
4. Treat `dependency-egps` jars as ordinary dependencies. They are allowed at compile or runtime, but the module must not require an eGPS launcher to start.
5. Add lightweight verification that matches the repo style. For small Java projects, plain `main`-based checks are acceptable if they clearly prove behavior.
6. Document the compile, run, and verification commands in the local project docs if the target repo does not already do so.

## Non-Negotiables

- Independent startup is the acceptance gate.
- Do not introduce `IModuleLoader`, `ModuleFace`, or host packaging in this phase.
- Preserve a clean seam so later adaptation into builtin or VOICE form is straightforward.
