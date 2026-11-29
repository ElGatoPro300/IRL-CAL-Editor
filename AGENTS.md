# AGENTS.md — IRL CAL Editor

This file provides guidance to all AI assistants (Cursor, Antigravity, Claude Code, Codex, Copilot) and developers working in this repository.

## Project Overview

**IRL CAL Editor** (`irlcal_editor`, mod ID `cal`) is a standalone client-focused lighting graphics engine and visual light editor built on top of `irl-core` for Minecraft 1.21.1 (Fabric), with optional interoperability when `irlite` (BBS CML IRLIGHTS) is loaded.

To eliminate legacy technical debt, monolithic UI panels, and mutable global state, the codebase follows the **BBS CML 3.0** engineering standards:
1. Strict **Domain / Adapter** separation and modular class boundaries.
2. **Orchestrator Panels** and **zero-UI processors/renderers** with strict class and method size limits.
3. Full **DRY centralization**, **zero mutable global state**, and complete **localization** across every supported language.

### Ecosystem & Compatibility

- **Core Engine**: `irl-core` (packaged in `libs/irl-core-<version>-<mc>.jar`) owns the shared lighting pipeline (`FramePipeline`, `ShadowEngine`, `Patcher`, `IrlSamplers`).
- **BBS Addon Interop**: When `irlite` is loaded, `CALLightsClient` defers shared `irl-core` installation and cookie initialization (`qualet.irlite.client.compat.IrliteCalCompat`) to `irlite`. Never break public compatibility surfaces relied upon by `irlite` without explicit coordination.
- **Reference Folder**: `open-source/` is kept purely as read-only reference material and is not part of the compiled source sets.

## ⚠️ Mandatory Engineering Standards (Read First)

ALL AI agents (Cursor, Antigravity, Claude Code, Copilot) and developers **MUST** strictly follow the two-part Feature Development Rules before writing, proposing, or modifying any code:

- **Part 1: Planning Protocol & AI Interaction**
  - Cursor: `.cursor/rules/FEATURE-RULES-PROTOCOL.mdc`
  - Antigravity / Generic: `.agents/rules/feature-rules-protocol.md`
  *(Enforces mandatory Phase 0–4 planning, NO code on first turn, search before create, and interrogation)*

- **Part 2: Architecture & Greenfield Standards**
  - Cursor: `.cursor/rules/FEATURE-RULES-ARCHITECTURE.mdc`
  - Antigravity / Generic: `.agents/rules/feature-rules-architecture.md`
  *(Enforces Domain/Adapter separation, DRY centralization, zero mutable global state, and strict LOC limits)*

## Strategic Roadmap & Architecture Docs

Before implementing or refactoring any subsystem in **IRL CAL Editor**, consult:

1. [`docs/architecture/cal-refactor-plan.md`](docs/architecture/cal-refactor-plan.md) — Incremental refactoring roadmap (`R0`–`R5`), dependency order, and Definition of Done.
2. [`docs/architecture/code-organization.md`](docs/architecture/code-organization.md) — Structural design patterns: Panels as Orchestrators, zero-UI processors, pass pipelines, and Domain/Adapter boundaries.
3. `.cursor/rules/PROJECT-STRUCTURE.mdc` (or `.agents/rules/project-structure.md`) — Short subsystem map; populated as subsystems are refactored and documented. Also see [`docs/architecture/README.md`](docs/architecture/README.md).

### Optional: Cursor + Antigravity CLI (`agy`) mode

When the user explicitly asks for **CLI mode** / **CLI + Cursor** / **modo CLI** (or similar), follow `.cursor/rules/SUBAGENT-AGY.mdc` or `.agents/rules/subagent-agy.md`. Default remains single-agent without invoking `agy`.

## Build Commands

```bash
./gradlew build              # Build the project
./gradlew compileClientJava  # Fast compilation check for main + client sources
./gradlew runClient          # Launch Minecraft client with the mod (primary testing method)
./gradlew jar                # Create JAR artifact only
./gradlew clean              # Clean build directory
```

There is no automated in-game test suite yet — runtime verification is done via `./gradlew runClient` (with and without Iris shaders). Domain modules must still be designed as pure Java so they can be unit-tested independently later.

**Do not modify gradle configuration** (`gradle/`, `gradlew`, `gradlew.bat`, `gradle.properties`, `build.gradle`) without explicit developer approval — this is an explicit rule from `CONTRIBUTING.md`.

## Code Style (from CONTRIBUTING.md — strictly enforced)

- Braces on new lines: `if (condition)\n{\n    ...\n}`
- All instance field/method access must use `this.`
- Max ~150 lines per method
- Soft limit ~600–800 lines per class (zero god objects)
- Float/Double/Long literals require capital suffixes: `1F`, `2D`, `3L` (omit `.0` on whole numbers unless decimal precision is intended, e.g. `1F`, `0.5F`)
- No `var` keyword; no redundant generic type args: use `new ArrayList<>()` not `new ArrayList<String>()`
- Comments in English; inline body comments use `/* */` not `//`
- Field/method order per class: constants → static fields → instance fields → static constructor → static methods → constructors → instance methods → nested types
- Mandatory import organization: always run `python tools/organize_imports.py` on every code change to enforce strict import ordering.
- No pure AI-generated unreviewed code (must be understood, architected, and tested).

## Mandatory Localization Rule — All AI Assistants

This rule applies to all AI assistants and developers, including UI widgets, tooltips, notifications, and exported data.

- All developer-authored user-facing labels, tooltips, dialogs, notifications, default content, and enum descriptions must use centralized `CALKeys` / `IKey` (`L10n`) backed by localization JSON files under `src/client/resources/assets/cal/assets/strings/` (for editor UI) and `src/main/resources/assets/cal/lang/` (for Minecraft keybinds/registry strings). Never hardcode displayed English or other natural-language text in Java or concatenate translated sentence fragments.
- Every added or changed translation key must be supplied in **every supported language** in the same change (`en_us`, `es_es`, `fr_fr`, `pt_br`, `pt_pt`, `ru_ru` in `assets/cal/assets/strings/`, and every language file present in `assets/cal/lang/`). English-only fallback copies, empty translations, and placeholders in non-English locales are prohibited.
- Review each translation in its actual target language: meaning, terminology, grammar, native script, formatting, and substitution placeholders. Parity checks do not establish linguistic correctness. If a translation cannot be verified confidently, explicitly report the uncertainty; never mark an English copy as a completed translation.
- Run `python tools/organize_lang.py --parity`, check JSON validity and placeholder parity, and inspect the changed strings for accidental English contamination. Verify language switching and translated UI labels in the client before reporting a localization change complete.
- Proper names, standard technical identifiers, file paths, serialized keys, and text supplied or imported by the user are data rather than developer-authored UI messages. Preserve these values; localize the surrounding labels and built-in defaults.

## Core Architectural Boundaries

### Module Split
- `src/main/java/` — Mod entrypoint (`CALLights`), shared/common definitions, and pure engine-agnostic domain models when shared.
- `src/client/java/` — Client lifecycle, rendering, gizmos, shaders/cookies, mixins, and editor UI.

### Domain vs Adapter Rule
- **Domain Layer**: Light models, animation tracks, keyframes, interpolation, undo snapshots, ray/drag/Euler math, and DTOs. Must be pure Java (plus JOML where applicable) with **zero** `net.minecraft.*`, `com.mojang.*`, or `net.irisshaders.*` imports.
- **Adapter Layer**: OpenGL state, Minecraft renderers, `MatrixStack` / `BufferBuilder`, `MinecraftClient` hooks, Iris/Sodium integrations, file I/O, and screen/widget rendering.
