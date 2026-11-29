---
trigger: always_on
glob:
description: IRL CAL Editor agent map — short feature orientation; populated as subsystems are refactored and documented.
---

# IRL CAL Editor — Agent Map

You are an expert developer for **IRL CAL Editor** (`irlcal_editor` / `cal`), a lighting graphics engine and editor built on `irl-core`. This file is a **short always-on map** that is **populated over time** as subsystems are refactored and documented.

## How to use this document

1. Use the sections below to identify which subsystem a request touches.
2. **Before changing a documented area**, open the linked deep-dive under `docs/architecture/`.
3. For roadmap and structure (always): `docs/architecture/cal-refactor-plan.md` and `docs/architecture/code-organization.md`.
4. Obey FEATURE-RULES Part 1 + Part 2 (`.cursor/rules/` or `.agents/rules/`).

Operational checklists live in deep-dives — keep them out of this file.

## Populating this map (important)

- **Do not** invent feature-map entries or deep-dives for unrefactored/unfinished subsystems on your own.
- Add or update a feature section when a subsystem refactor lands and is documented.
- Keep each entry concise (2–4 lines) + `Detail: docs/architecture/<name>.md`.

## Hard rules (always)

- UI strings use `CALKeys` / `IKey` (`L10n`); never hardcode user-facing text.
- Domain layer: pure Java, **zero** `net.minecraft.*` / OpenGL / Iris imports; adapters own rendering, mixins, and I/O.
- Zero mutable `public static` state across panels, gizmo, or managers (preserve `irlite` compatibility where documented).
- Panels orchestrate; heavy math and batch logic live in zero-UI processors.
- Class ~600–800 LOC, methods ~150 LOC (see Part 2).

Details:

- Refactor roadmap → `docs/architecture/cal-refactor-plan.md`
- Structure patterns → `docs/architecture/code-organization.md`
- Folder index → `docs/architecture/README.md`

---

## Feature map

### Domain & Persistence (`math/`, `manager/`, `animation/`)

Pure orientation math (`LightOrientationMath`), ray/gizmo math (`GizmoRayMath`), unified light snapshots/cloning (`LightInstanceDto`, `LightDtoMapper`), decoupled undo history (`CALUndoManager`), world JSON persistence (`LightSaveManager`), and animation clipboard/time utilities (`TimelineClipboard`, `TimelineTimeFormatter`).

### 3D Gizmo (`gizmo/`)

Coordinator (`LightGizmo`), scoped state (`LightGizmoState`), constants (`GizmoConstants`), mesh primitive builder (`GizmoMeshPrimitives`), and overlay renderer (`LightGizmoRenderer`).

### Editor Shell & Panels (`ui/`)

Scoped session state (`EditorSessionState`), key name formatting (`KeyNameHelper`), `CALEditorPanel` orchestrator + collaborators (`EditorTopMenuBar`, `LightOutlinerPanel`, `EditorSettingsPopup`, `SettingsEngineTabs`, `ViewportContextMenu`, `EditorStatusBar`), `LightInspectorPanel` + `inspector/*`, and `AnimationEditorPanel` + `timeline/*`.

---

## Related docs

- `docs/architecture/cal-refactor-plan.md` — incremental refactoring phases (`R0`–`R5`)
- `docs/architecture/code-organization.md` — orchestrators, processors, passes, Domain/Adapter
- `AGENTS.md` — build, style, localization, Domain vs Adapter overview
- `CONTRIBUTING.md` — contribution and style enforcement
