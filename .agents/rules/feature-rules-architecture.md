---
trigger: always_on
glob:
description: Part 2 of 2 of IRL CAL Editor Engineering Standards — Modular architecture, Domain/Adapter separation, DRY, state management, and code quality rules.
---

# Feature Development Rules (Part 2/2) — Architecture Standards & Modularity

> [!IMPORTANT]
> **This is Part 2 of a 2-part engineering constitution for IRL CAL Editor (aligned with BBS CML 3.0 standards).**
> - **Part 1**: `.agents/rules/feature-rules-protocol.md` — Planning protocol, AI agent behavior, and pre-implementation workflow.
> - **Part 2 (This document)**: `.agents/rules/feature-rules-architecture.md` — Architecture rules, centralization, state management, and code boundaries.
>
> **Both documents are mandatory and must be followed together for every code modification.**

---

## §1 — Domain / Adapter Separation (High-Level vs Low-Level)

**IRL CAL Editor** strictly enforces a two-layer architectural boundary:

### Domain Layer (High-Level — Engine-Agnostic)
- Contains light data models (`LightInstance`, `LightConfigData`), animation models (`LightAnimation`, `LightAnimationTrack`, `LightKeyframe`, `LightInterpolation`), undo/snapshot models, serialization DTOs, pure math (Euler ↔ direction, ray/plane/torus/AABB intersection, drag math, color conversion), and editor session state.
- **Rules**: Pure Java (plus JOML math types where appropriate). **Zero direct imports** from `net.minecraft.*`, `com.mojang.*`, `me.jellysquid.*`, `net.caffeinemc.*`, `net.irisshaders.*`, or `org.lwjgl.*`.
- This layer must remain completely decoupled from game engine and UI rendering internals so it can be compiled and unit-tested independently.

### Adapter Layer (Low-Level — Engine-Specific)
- Contains renderers (`LightGizmoRenderer`, `LightGuideRenderer`, `CLBatcher`), OpenGL/cookie uploads (`CookieArray`, `CLTexture`), mixins, `MinecraftClient` camera/input glue (`CALEditorScreen`), `irl-core` integration (`LightDriver`, `CALPatcherHost`), file I/O (`LightSaveManager`, `CalSettings`), and UI widgets/panels.
- **Rules**: All engine-specific, OpenGL, and Minecraft calls must live here, consuming pure Domain data/results rather than embedding domain math inline.

```java
/* WRONG — Domain/math logic directly coupled to Minecraft rendering and static UI state */
public class LightGizmo
{
    public static int hoveredHandle;
    public void renderAndIntersect(MatrixStack matrices) { ... }
}

/* RIGHT — Pure math/state in Domain; Adapter handles OpenGL/Minecraft rendering */
public final class GizmoRayMath
{
    public static boolean intersectTorus(...) { ... } /* Pure math, no MC/GL imports */
}

public class LightGizmoRenderer /* Adapter layer handles MatrixStack/BufferBuilder */
{
    public void render(LightGizmoState state, MatrixStack matrices, ...) { ... }
}
```

---

## §2 — Mandatory Centralization (DRY)

**If any logic or pattern appears in 2 or more places, extract it to a shared component.**

1. **Java Logic**: Repeated mapping (e.g., Point vs. Spot DTO mapping), light collection for snapshots/saves, Euler ↔ direction math, color conversions, and repeated UI field rows must live in shared `*Helper`, `*Math`, `*Mapper`, or section builder classes. Never duplicate sequences across panels or managers.
2. **UI Chrome & Trackpads**: Repeated settings rows (e.g., engine trackpads, inspector property rows) should be driven by descriptors/helpers rather than copy-pasting dozens of near-identical render/click/drag blocks.
3. **Search First**: Before creating any new helper, search existing utilities across the codebase and extend existing solutions instead of creating parallel helpers.

---

## §3 — State Management & Code Boundaries

### §3.1 — Zero Mutable Global State
- **Prohibited**: `public static` fields holding mutable UI flags, layout dimensions, active selections, pressed keys, copied items, or rendering flags.
- **Allowed**: `public static final` for immutable compile-time constants (`IKey`, `CLIcon`, math constants), or temporary explicit compatibility facades strictly required by external callers (`irlite`) while migrating, clearly marked and backed by scoped state.
- **Rule**: State must live in scoped state/session objects (`EditorSessionState`, `LightGizmoState`, `LightManager`, `CalSettings`, `LightConfig`) passed explicitly via constructors or context objects.

### §3.2 — Size and Responsibility Limits
- **Methods**: Maximum **~150 lines**. Extract focused sub-routines with descriptive names.
- **Classes**: Soft limit of **~600–800 lines**. Decompose multi-responsibility classes into focused collaborators.
- **God Objects**: Zero tolerance. Classes handling layout, rendering, input hit-testing, settings dialogs, and context menus simultaneously must be decomposed.

### §3.3 — Persistence & Localization
- **Data Persistence**: Persistent world lights and user settings must preserve backwards compatibility with existing JSON schemas (`saved_lights/*.json` and `cal_lights_settings.json`) and cleanly separate domain mapping from disk I/O.
- **UI Strings**: All developer-authored user-facing text must resolve through `CALKeys` / `IKey` (`L10n`) and localization JSON files. Hardcoded labels, tooltips, notifications, or English fallbacks in Java are forbidden. Every added or changed key must exist and be meaningfully translated into every supported locale (`en_us`, `es_es`, `fr_fr`, `pt_br`, `pt_pt`, `ru_ru` in `strings/`, and every language file in `lang/`) in the same change. Copying English into other locales, empty values, and placeholder translations are prohibited. See `AGENTS.md` for mandatory localization verification.

### §3.4 — Import Organization (Mandatory)
- **Strict Import Ordering**: Every modified or newly created Java file **must** have its imports formatted and ordered according to project standards.
- **Enforcement**: Always run `python tools/organize_imports.py` on every code modification. Never commit unorganized or unused imports.

---

## §4 — Structural Patterns to Enforce (from `code-organization.md`)

- **Panel = Orchestrator**: Editor panels (`CALEditorPanel`, `LightInspectorPanel`, `AnimationEditorPanel`) wire collaborators (menu bar, outliner, viewport context menu, settings dialog, inspector sections, timeline controller) and coordinate visibility/focus. They do not implement 1,000-line `render()`/`mouseClicked()` monoliths inline.
- **Pure Logic in Processors**: Raycasting, gizmo drag math, keyframe sorting/copy/paste, time formatting, and Euler/direction conversions live in zero-UI processor/math classes.
- **Renderers as Pipelines of Passes**: 3D gizmos and guide renderers separate mesh primitive generation, pass state setup/cleanup, and coordination.
- **Finished Extractions**: Whenever logic is extracted to a collaborator or helper, migrate **all** call sites immediately. Never leave dead inline duplicates behind.

---

## §5 — Architecture Quick Checklist

Before any commit or PR:

- [ ] Domain logic has zero `net.minecraft.*`, `com.mojang.*`, `net.irisshaders.*`, or `org.lwjgl.*` imports.
- [ ] No duplicated mapping, ray math, or UI row blocks across classes.
- [ ] No `public static` mutable variables used for passing UI or runtime state (outside explicitly documented compatibility shims if needed).
- [ ] All user-facing UI strings use `CALKeys` / `IKey` (`L10n`) with full multi-language parity.
- [ ] Imports organized cleanly on every changed file (`python tools/organize_imports.py`).
- [ ] Methods are under ~150 lines; classes under ~800 lines.
- [ ] Panel classes act as orchestrators rather than monoliths.
