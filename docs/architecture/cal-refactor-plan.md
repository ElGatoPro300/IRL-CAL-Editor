# IRL CAL — Refactoring Roadmap (`R0`–`R5`)

This roadmap defines the incremental refactoring of **IRL CAL** to meet **BBS CML 3.0** engineering standards without breaking existing world saves (`config/irlcal/saved_lights/*.json` with legacy migration from `config/cal_lights/saved_lights`), settings (`config/irlcal/settings.json` with legacy migration from `cal_lights_settings.json`), `irl-core` integration, or optional `irlite` compatibility.

## Phases

### R0 — Governance & Tooling Bootstrap
- Port and adapt `AGENTS.md`, `CONTRIBUTING.md`, `.agents/rules/`, `.cursor/rules/`, and `docs/architecture/`.
- Move and upgrade `tools/organize_imports.py` and add `tools/organize_lang.py`.
- Confirm green baseline build (`./gradlew compileClientJava`).

### R1 — Pure Domain Helpers, Session State, & Save/Undo DRY
- Extract pure math (`LightOrientationMath` for Euler ↔ direction; shared light collection/snapshot helpers).
- Unify Point/Spot mapping in `LightSaveManager` via `LightDtoMapper` (eliminating duplicate mapping blocks and centralizing `LightManager` snapshot iteration).
- Extract `EditorSessionState` to eliminate mutable `public static` UI/session state from `CALEditorPanel`.
- Keep `LightManager`, `LightInstance`, `LightConfig`, and `CookieArray` public contracts compatible with `irlite`.

### R2 — `LightGizmo` Decomposition (~1,500 LOC → focused modules)
- Extract `GizmoRayMath` (pure raycasting, torus/plane/AABB/trackball intersection, screen projection helpers).
- Extract `GizmoMeshPrimitives` (cone, sphere, arc3D, box, quad geometry builders).
- Extract `LightGizmoRenderer` (pass state, translate/rotate/scale/combined drawing, active guides).
- Leave `LightGizmo` / `LightGizmoController` as a clean coordinator/facade for `CALEditorScreen` and `LightGuideRenderer`.

### R3 — `CALEditorPanel` Orchestrator Extraction (~2,709 LOC → orchestrator + collaborators)
- Extract `EditorTopMenuBar` (top menu bar, tabs, toolbar, Files/Windows dropdowns).
- Extract `EditorStatusBar` (bottom diagnostics, camera speed, pressed keys, mouse/scroll info).
- Extract `LightOutlinerPanel` (left sidebar: search filter, light list, add/delete/visibility/duplicate actions).
- Extract `EditorSettingsPopup` (4 categories: General, Interface, Keybinds, Engine — with data-driven engine trackpad rows instead of duplicated rendering/input code).
- Extract `ViewportContextMenu` (right-click raycast creation/actions popup).
- Refactor `CALEditorPanel` into a thin orchestrator managing layout sizing, slide/zoom transitions, focus, and delegating to collaborators.

### R4 — `LightInspectorPanel` & `AnimationEditorPanel` Decomposition
- `LightInspectorPanel` (~1,200 LOC): extract section renderers/handlers (Transform & Direction, Light & Color, Volumetric & Shadows, Gobo/Cookie & Presets) and reuse `LightOrientationMath` + color helpers.
- `AnimationEditorPanel` (~1,387 LOC): extract `TimelineTimeFormatter`, `TimelineClipboard`, `TimelineRenderer`, and `TimelineInputController`, keeping `AnimationEditorPanel` as an orchestrator.

### R5 — Localization Parity, Style Hygiene, & Final Verification
- Replace remaining hardcoded user-facing strings (e.g., light creation actionbar messages in `CALLightsClient`) with `CALKeys` / `IKey`.
- Audit translation files across `src/client/resources/assets/cal/assets/strings/` and `src/main/resources/assets/cal/lang/` with `python tools/organize_lang.py --parity`.
- Apply `CONTRIBUTING.md` style standards across refactored files and run `python tools/organize_imports.py --check`.
- Verify full `./gradlew build` and runtime testing via `./gradlew runClient` (Iris shaders ON & OFF).
