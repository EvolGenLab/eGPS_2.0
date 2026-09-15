# VOICE Module Workflow

Use this reference after selecting the VOICE form.

## Goal

Adapt an existing business capability into a VOICE workflow without rewriting the business core.

## Recommended Flow

1. Identify the reusable core:
   - algorithms
   - orchestration services
   - input normalization and validation
2. Identify what should move into the VOICE layer:
   - parameter registration
   - example text generation
   - parameter-to-service mapping
   - console-style or result-panel reporting
3. Replace or wrap old entrypoints:
   - standalone `main` entrypoints become optional helpers
   - standalone panel actions become VOICE `execute(...)` behavior
   - module metadata moves into the selected VOICE form when applicable
4. Keep output compact and explicit. VOICE modules should report what ran and what result was produced.
5. Preserve existing tests for the core logic, then add VOICE-specific checks for parameter flow and execution.

## Starting Point Variants

### From business core only

- Add the selected VOICE wrapper around the existing service layer.
- Start with one or two curated examples so users can discover the required parameters quickly.

### From a standalone app

- Reuse the existing service layer.
- Re-express the old CLI or GUI inputs as VOICE parameters.
- Keep the old app only if the project still needs a standalone mode.

### From an existing builtin module

- Decide whether the VOICE behavior is the new top-level module or a dockable child tool.
- Reuse existing host-facing metadata when the VOICE form requires it.
