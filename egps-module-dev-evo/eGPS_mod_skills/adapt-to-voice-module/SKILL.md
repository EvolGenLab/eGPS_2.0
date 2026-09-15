---
name: adapt-to-voice-module
description: Use when an existing Java module, business core, or app needs to be adapted into an eGPS VOICE workflow and the correct VOICE form must be chosen from project context.
---

# Adapt To VOICE Module

This skill guides adaptation of an existing business core, standalone app, or eGPS module into a VOICE-capable workflow. It does not assume a single VOICE base class up front. It first determines which VOICE form fits the target project.

## When to Use

- The user wants VOICE-style parameter input and execution.
- The project already has core logic, a standalone app, or an eGPS module.
- The correct VOICE entry form is not yet implemented.
- The agent needs to decide between full-module, dockable-subtab, or embedded-panel VOICE integration.

Do not use this skill when the user only needs a standalone CLI or a classic `ModuleFace` builtin module.

## Read These Files

- Read [references/voice-form-selection.md](references/voice-form-selection.md) before choosing inheritance or host wiring.
- Read [references/voice-module-workflow.md](references/voice-module-workflow.md) before moving entrypoints or execution flow.
- Read [references/voice-validation-checklist.md](references/voice-validation-checklist.md) before claiming the VOICE adaptation is complete.
- Read [../adjust-itools-to-builtin-module/references/egps-module-system-overview.md](../adjust-itools-to-builtin-module/references/egps-module-system-overview.md) for background on `IModuleLoader`, `ModuleFace`, and module discovery.

## Workflow

1. Inspect the target project and separate business logic from entrypoints, GUI glue, and host integration.
2. Choose the VOICE form from project evidence, not habit:
   - full VOICE module or tool tab: `TabModuleFaceOfVoice`
   - VOICE subtab attached to an existing computational module: `DockableTabModuleFaceOfVoice`
   - existing panel that only needs VOICE input and execution helpers: `AbstractGuiBaseVoiceFeaturedPanel`
3. If the project evidence does not make the target form clear, ask the user directly before changing inheritance.
4. Keep the business core reusable. The VOICE layer should register parameters, generate examples, execute the task, and report output.
5. Add meaningful examples, not only bare parameter registration. VOICE users should be able to discover at least one realistic input path from the module itself.
6. If the project needs a packaged JAR and the artifact name is not already fixed by local conventions, ask the user what the JAR should be called before writing packaging scripts or deployment docs.
7. Verify parameter registration, example generation, execution output, packaging behavior when required, and error handling before claiming the adaptation is done.

## Non-Negotiables

- Do not assume `TabModuleFaceOfVoice` unless the project really wants a full VOICE module.
- Do not move business rules into the VOICE wrapper.
- Do not claim the adaptation is complete from compilation alone.
- Do not silently invent a deployable JAR name when the project has no clear naming convention.
- If startup or packaging is required, follow the host project’s own deployment path after the VOICE form works.
