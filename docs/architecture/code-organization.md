# IRL CAL Editor — Code Organization & Structural Architecture

This document defines the structural patterns, architectural boundaries, and class responsibilities for **IRL CAL Editor**, adopting the **BBS CML 3.0** modular architecture standards.

Code style formatting (`this.`, Allman braces, `/* */`, generic diamond syntax, literal suffixes) is governed by `CONTRIBUTING.md`. This document governs **software architecture, modularity, and maintainability**.

---

## 1. Core Architectural Principle

Treat large editors, controllers, and 3D renderers as **Orchestrators**.

Orchestrators wire panels, state objects, controllers, and rendering pipelines together; they **never** embed thousand-line `render()` / `mouseClicked()` loops, inline ray-intersection math, vertex primitive builders, or duplicated property mapping.

---

## 2. Structural Patterns

### 2.1 Panel = Orchestrator

- **Single Responsibility**: An editor panel owns **visibility, active selection coordination, mode transitions, and wiring collaborators**.
- **Collaborators in Dedicated Classes**:
  - `CALEditorPanel` delegates top menu bar, status bar, left light outliner, right inspector host, bottom timeline host, viewport context menu, settings dialog, and shader patcher host to dedicated UI collaborators.
  - `LightInspectorPanel` delegates sections (Transform, Direction/Spot, Color/Intensity, Volumetric, Shadows, Gobo/Cookie, Presets) and shared field builders.
  - `AnimationEditorPanel` delegates time formatting, clipboard operations, track/curve rendering, and drag/selection input handling.

### 2.2 Scoped State Over Static Globals

- **No Static UI State**: Layout dimensions, sidebar visibility, active rebinding keys, pressed-key lists, copied lights, and camera speed live in scoped state classes (`EditorSessionState`, `LightGizmoState`) rather than `public static` fields on panels.
- **Explicit Context**: `CALEditorScreen`, `CALEditorPanel`, `LightGizmoController`, and `CALUndoManager` receive or share explicit references to state objects instead of reading static fields across classes.

### 2.3 Pure Logic in Domain & Zero-UI Processors

- **Domain Layer (Zero Minecraft/OpenGL Imports)**:
  - Models: `LightInstance`, `LightAnimation`, `LightAnimationTrack`, `LightKeyframe`, `LightInterpolation`, `LightDto`.
  - Pure Math & Processors: `LightOrientationMath` (Euler ↔ direction), `GizmoRayMath` (ray-AABB, ray-torus, ray-plane, projection), `GizmoDragProcessor`, `TimelineClipboard`, `TimelineTimeMath`.
- **Finished Extractions**: Whenever math or mapping is extracted into a helper (`LightDtoMapper`, `LightOrientationMath`), migrate every call site immediately and delete old duplicates.

### 2.4 Renderers as Pipelines of Passes

- **Coordinator + Primitives + Passes**:
  - `LightGizmoController` owns selection/hover/drag state and delegates math to `GizmoRayMath`.
  - `LightGizmoRenderer` handles OpenGL/Minecraft render pass state (`MatrixStack`, `BufferBuilder`, depth/blend) and sequences drawing via `GizmoMeshPrimitives`.

### 2.5 Package Organization by Role

- `elgatopro300.cal_lights.animation` — pure animation tracks, keyframes, interpolation.
- `elgatopro300.cal_lights.math` — pure orientation, color, and gizmo ray/drag math (zero MC/GL imports).
- `elgatopro300.cal_lights.manager` — light registry, undo history, world save/load orchestration, DTO mapping.
- `elgatopro300.cal_lights.gizmo` — gizmo state/controller, renderer, mesh primitives.
- `elgatopro300.cal_lights.ui` — screens, theme/L10n, session state, reusable elements, and decomposed panel collaborators under `ui.panels.*`.
- `elgatopro300.cal_lights.light` — `irl-core` integration (`LightDriver`, `LightConfig`, `AutoLightManager`, `CookieArray`, `LightGuideRenderer`).
- `elgatopro300.cal_lights.client.mixin` — Minecraft & Iris mixin hooks.

---

## 3. Size Heuristics & Class Boundaries

| Metric | Limit | Mandatory Action |
|---|---|---|
| Method length | ~150 LOC | Extract focused sub-routines with descriptive names. |
| Class length | ~600–800 LOC | Decompose into collaborating classes. |
| Responsibilities per class | 1 cohesive role | Separate state/math from UI/rendering. |

---

## 4. Quick Verification Checklist

- [ ] Panel classes act as orchestrators; sub-views and dialogs live in dedicated collaborators.
- [ ] Pure math, DTO mapping, and animation/clipboard logic have zero `net.minecraft.*` or OpenGL imports.
- [ ] Renderers isolate OpenGL state and mesh primitives from interaction logic.
- [ ] Class length is under ~800 LOC; methods are under ~150 LOC.
- [ ] No `public static` mutable variables are used to pass UI or editor state.
