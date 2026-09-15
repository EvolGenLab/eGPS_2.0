# VOICE Form Selection

Use this reference before choosing a VOICE base class.

## Selection Matrix

| Project situation | Recommended VOICE form | Why |
|---|---|---|
| The project needs a full VOICE-capable module or tab that can stand on its own inside eGPS | `TabModuleFaceOfVoice` | It bundles module identity, parameter UI, example generation, and console-style execution in one module-oriented type. |
| The project needs a VOICE-powered subtab under an existing computational module | `DockableTabModuleFaceOfVoice` | It is designed to attach to an existing module face instead of acting as the top-level module loader. |
| The project already has a GUI panel and only needs VOICE parameter parsing plus execution helpers | `AbstractGuiBaseVoiceFeaturedPanel` | It wraps VOICE input and execution behavior around an existing GUI-oriented panel workflow. |

## Practical Triggers

- Choose `TabModuleFaceOfVoice` when the user talks about a VOICE module, a VOICE tool tab, or a standalone VOICE-capable eGPS tool.
- Choose `DockableTabModuleFaceOfVoice` when the new VOICE behavior belongs inside another host module, view, or multi-tab workflow.
- Choose `AbstractGuiBaseVoiceFeaturedPanel` when the user already has a panel-based interface and wants VOICE support without turning that panel into the loader itself.

## When To Ask

Ask the user only if project evidence does not settle the target shape. Typical ambiguity:

- the user says “make it VOICE” but does not say whether it should be a full module or a child tab
- the existing code has both a host module and a reusable panel, and either could become the VOICE entry

## Technical Background

VOICE (**V**ersatile **O**pen **I**nput **C**lick **E**xecute) is a framework in eGPS 2.1+ for building parameter-driven GUI modules. Developer API package: `egps2.builtin.modules.voice`.

`TabModuleFaceOfVoice` and `DockableTabModuleFaceOfVoice` are in the `fastmodvoice` subpackage; `AbstractGuiBaseVoiceFeaturedPanel` is in `template`. See the current [VOICE architecture](../../../../egps-shell/manuals/01_VOICE_architecture.md) and the corresponding classes under sibling `egps-shell/src`.

### Four-layer architecture

1. **Hosting layer** — decides whether the module appears as a floating dialog, main-frame tab, or dockable sub-tab.
2. **Shared GUI layer** — standard layout with bookmark tree, input area, and operation controls. Built around `VersatileOpenInputClickAbstractGuiBase`.
3. **Parameter layer** — turns text parameters into structured values; handles parsing, assignment, and example generation.
4. **Execution layer** — your own analysis or processing logic.

### Three hosting styles in detail

**`AbstractGuiBaseVoiceFeaturedPanel`** — a floating-dialog-oriented wrapper over the shared GUI base. Best for lightweight tools that open as standalone dialogs. The panel itself is not a module loader; it wraps VOICE input and execution behavior around an existing GUI panel workflow.

**`TabModuleFaceOfVoice`** — embeds the VOICE GUI model into a main-frame tab and can add a console area below the main interaction area. This is a full module type: it bundles module identity, parameter UI, example generation, and console-style execution. It participates in normal module discovery.

**`DockableTabModuleFaceOfVoice`** — a sub-tab that attaches to an existing parent module. It extends `TabModuleFaceOfVoice`, so it also implements `IModuleLoader` through inheritance, but discovery explicitly excludes it as a standalone module. Its constructor takes a parent `ComputationalModuleFace`; callers initialize the child GUI with `initializeGraphics()`. Best for grouped tools where several related steps live under one parent module (e.g., comparative-genomics pipelines, transcriptomics workflows).

### Implementation notes

- `DockableTabModuleFaceOfVoice` and `AbstractGuiBaseVoiceFeaturedPanel` have different attachment models and lifecycle hooks from `TabModuleFaceOfVoice`. Do not assume the pattern mirrors `TabModuleFaceOfVoice` directly.
- When no code example is available for a chosen form, infer the implementation from the class hierarchy, the selection matrix above, and any available eGPS base-library source or Javadoc.
