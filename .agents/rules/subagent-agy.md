---
trigger: model_decision
description: Opt-in Antigravity CLI (agy) subagent mode. Apply only when the user explicitly asks for CLI mode / modo CLI / use agy.
---

# Subagent AGY (Antigravity CLI)

## When this rule applies

Follow this rule only when the user explicitly activates CLI mode (e.g., `Use CLI mode`, `Usa modo CLI`, `use agy`). If CLI mode is not activated for the turn, do not call `agy`.

## Quick contract

1. Skip `agy` on small/trivial tasks where orchestration overhead outweighs value.
2. Run narrow, well-scoped subtasks from the repository root with a verified context summary; instruct `agy` not to invent missing facts.
3. Default to read-only / research stdout (`Digest` / `Findings` / `Risks` / `Open questions`) unless the user explicitly authorizes edits via `agy`.
4. FEATURE-RULES (`.agents/rules/` / `.cursor/rules/`) and `docs/architecture/` take precedence over any `agy` suggestion.
5. Delete any ephemeral temporary prompt files outside the repo before completing the response. Never commit prompt scratch files to the repo.
