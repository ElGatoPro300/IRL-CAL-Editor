---
trigger: always_on
glob:
description: Part 1 of 2 of IRL CAL Editor Engineering Standards — Mandatory planning protocol, AI agent behavior, and pre-implementation workflow.
---

# Feature Development Rules (Part 1/2) — Engineering Protocol & AI Workflow

> [!IMPORTANT]
> **This is Part 1 of a 2-part engineering constitution for IRL CAL Editor (aligned with BBS CML 3.0 standards).**
> - **Part 1 (This document)**: `.agents/rules/feature-rules-protocol.md` — Planning phases, AI interaction rules, and pre-implementation workflow.
> - **Part 2**: `.agents/rules/feature-rules-architecture.md` — Architecture rules, Domain/Adapter separation, DRY, state management, and modularity standards.
>
> **Both documents are mandatory and must be followed together for every code modification.**

---

## §0 — Scope and Enforcement

These rules apply to **every** code change in **IRL CAL Editor**.

- **Developers** must follow the planning protocol (§1) before writing code.
- **AI agents** must strictly obey agent rules (§2). An agent that skips planning or interrogation produces non-compliant code that must be rejected.
- **Exemptions**: Trivial changes (typo fixes, comment updates, single-line format fixes) are exempt from the full planning phases but must still adhere to Part 2 architecture rules.

---

## §1 — Mandatory Planning Protocol: Plan Before Code

**No implementation code may be written until planning phases are complete.** Jumping directly to coding is the root cause of technical debt and architectural degradation.

### Phase 0 — Impact Analysis

Before proposing any implementation, answer these 5 questions:

1. **Which subsystem does this change touch?** Cross-reference with `docs/architecture/cal-refactor-plan.md`, `docs/architecture/code-organization.md`, and `.agents/rules/project-structure.md` (or `.cursor/rules/PROJECT-STRUCTURE.mdc`).
2. **Which classes/files will be created or modified?** If more than 5 files are affected, the change is architecturally significant and requires extra scrutiny.
3. **Does similar functionality already exist?** Search existing utilities, helpers, processors, and pipelines. Extend existing code — never duplicate.
4. **What is the blast radius?** Could this break light saving/loading, undo/redo, gizmo interaction, shader patching, or `irlite` compatibility?
5. **Is this logic Domain or Adapter?** Does it belong in engine-agnostic pure Java (Domain) or in Minecraft/OpenGL/Iris-coupled classes (Adapter)?

### Phase 1 — Blueprint (Design Document)

For any change touching more than 2 files or modifying more than a single method, produce a design blueprint before coding:

- **Problem statement**: What is being solved, refactored, or added, and why.
- **Proposed approach**: High-level design and architectural pattern (Orchestrator, Pass, Processor, Pure Utility, etc.).
- **Affected classes and roles**: Exact responsibilities of each created/modified class.
- **Public API surface**: Signatures and contracts of new methods, fields, or interfaces (including `irlite` compatibility notes if applicable).
- **Risks and trade-offs**: What could go wrong? What alternatives were considered?

### Phase 2 — Interrogation of Unknowns

**Ambiguity must be resolved before implementation, not during.** Explicitly list:

- Assumptions being made and whether they have been verified.
- Unspecified edge cases, interactions, or user preferences.
- Behavior variations (e.g., standalone CAL vs. `irlite` loaded; Iris shaders ON vs. OFF).

AI agents **must** present these questions to the developer and wait for answers before writing any code.

### Phase 3 — Incremental Implementation

- Implement in small, atomic steps. Each step must compile cleanly (`./gradlew compileClientJava`).
- After each significant step, verify that existing features remain unbroken.
- Keep commits granular and descriptive (`CONTRIBUTING.md`).

### Phase 4 — Verification and Review

- Compile and build verification via `./gradlew compileClientJava` / `./gradlew build`.
- **In-game testing** via `./gradlew runClient` is mandatory for behavioral/UI/rendering changes.
- If rendering or shaders are touched, test **with and without shaders** (Iris/Sodium).
- Run `python tools/organize_imports.py` on every modified Java file to maintain strict import ordering.
- Run `python tools/organize_lang.py --parity` whenever translation keys change.
- Verify that changes strictly adhere to the ~600–800 LOC class limit and ~150 LOC method limit.

---

## §2 — Rules for AI Agents

These rules are **mandatory behavioral constraints** for any AI agent working on this codebase.

### §2.1 — No Code on First Turn

When requested to implement a feature, refactor, or non-trivial bugfix, the AI agent **must not** produce implementation code in its first response. It must:
1. Complete Phase 0 (Impact Analysis).
2. Present a concise Blueprint (Phase 1).
3. List clarifying questions (Phase 2).
4. Wait for developer approval before writing any code.

*Exception*: If the developer explicitly instructs to "skip planning" for a trivial fix, the agent may proceed directly.

### §2.2 — Mandatory Interrogation (Ask Before Assuming)

If the developer's prompt is ambiguous or underspecified, the agent must ask:
- Target architecture and extraction boundaries.
- Desired behavior with vs. without Iris shaders or `irlite`.
- Interaction with existing saved light data and settings.
- Never guess user intent on architectural decisions.

### §2.3 — Search Before Create

Before creating any new class, method, or helper, the agent must actively search the codebase for existing utilities and patterns. Propose extending existing code before creating new files.

### §2.4 — Never Copy Monoliths

Never copy-paste monolithic panels, mixed math/render loops, or legacy global-state patterns (including from `open-source/`). Reimplement cleanly using decomposed orchestrators, processors, and passes.

### §2.5 — Respect Existing Architecture

Never introduce a parallel pattern if an established system already exists (e.g., use `CALKeys` / `IKey` / `L10n` for UI text, centralized session/config objects instead of `public static` flags, and `irl-core` pipelines for light submission/patching).

### §2.6 — Surgical Bugfixes

Bugfixes must be minimal and localized. Never refactor unrelated code during a bugfix unless fundamentally required.

---

## §3 — Protocol Quick Checklist

Before any commit or PR:

- [ ] Completed Phase 0 Impact Analysis.
- [ ] Submitted Blueprint and obtained developer sign-off.
- [ ] Clarified all ambiguities and edge cases beforehand.
- [ ] Searched codebase for existing reusable helpers before adding new ones.
- [ ] Verified no monolithic copy-paste or duplicate logic was introduced.
- [ ] Organized imports on all modified files (`python tools/organize_imports.py`).
- [ ] Verified localization parity (`python tools/organize_lang.py --parity`).
- [ ] Compiled cleanly (`./gradlew build` / `./gradlew compileClientJava`) and tested in-game (`./gradlew runClient`).
- [ ] Validated rendering with shaders ON and shaders OFF (if rendering touched).
- [ ] Confirmed compliance with Part 2 (Architecture Standards).
