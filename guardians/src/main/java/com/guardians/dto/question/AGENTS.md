<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# question

## Purpose
Request and response DTOs for the Q&A "question" feature (wargame-scoped questions; answers are documented under `../answer/`).

## Key Files
None directly in this directory (all content is in `req/` and `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [req/](req/AGENTS.md) | Create/update question request DTOs |
| [res/](res/AGENTS.md) | Question detail/list, create/update response DTOs |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` / `Res<Action><Entity>Dto` naming convention under `req/`/`res/`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; question DTOs carry `wargameId`/`wargameTitle` since questions are scoped to a specific wargame.

## Dependencies

### Internal
Maps from `../../domain/board/entity/Question`. Used in `../../controller/` Q&A endpoints alongside `../answer/`.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
