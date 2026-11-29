# Architecture Docs (IRL CAL Editor)

Agent and contributor reference for the **IRL CAL Editor** refactoring and ongoing development, aligned with **BBS CML 3.0** engineering standards.

Always-on orientation: `.cursor/rules/PROJECT-STRUCTURE.mdc` (and `.agents/rules/project-structure.md`).

## Planning & Structure

| Doc | Topic |
|-----|--------|
| [cal-refactor-plan.md](cal-refactor-plan.md) | Incremental refactoring roadmap (`R0`–`R5`), dependency order, and Definition of Done |
| [code-organization.md](code-organization.md) | Orchestrators, zero-UI processors, pass pipelines, Domain/Adapter separation |

## Related Files

- `AGENTS.md` — project overview, build commands, style summary, localization mandate
- `CONTRIBUTING.md` — full feature and code contribution rules
- `tools/organize_imports.py` — strict import ordering and cleanup
- `tools/organize_lang.py` — translation JSON sorting and key parity verification
