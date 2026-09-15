# Standalone To Builtin Map

Use this reference when converting an existing independent module into a builtin eGPS module.

## Mapping Principles

Keep the business core intact and swap the integration shell around it.

## Common Part Mapping

| Standalone Part | Builtin Counterpart | Rule |
|---|---|---|
| `main` application entry | `IModuleLoader` implementation | Move startup responsibility into module metadata and face construction. |
| Standalone panel or window content | `ModuleFace` subclass | Rehost the UI instead of rewriting the underlying service calls. |
| Core service and algorithms | Same core layer | Preserve behavior and signatures unless integration truly requires a small refactor. |
| Standalone smoke tests | Keep when useful | They still protect the host-agnostic behavior. |
| Deployment by classpath or direct run | JAR under builtin dependency location | Package only the runtime classes needed by the host. |

## Adaptation Rules

- Do not move domain code into the loader class.
- Keep loader responsibilities thin: metadata, category, version, and face creation.
- Keep the hosted face responsible for user interaction, not for implementing business rules.
- If the standalone module had both CLI and GUI, the builtin adaptation usually comes from the GUI or panel side, not from the CLI entrypoint.
- If the standalone module has weak boundaries, improve only enough to create a clean host-facing seam.

## Category And Metadata

Choose module category, tab name, description, and version intentionally. These are part of the user-facing builtin contract, not throwaway placeholders.
