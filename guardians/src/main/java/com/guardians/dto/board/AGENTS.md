<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# board

## Purpose
Request and response DTOs for the community board feature (posts + comments).

## Key Files
None directly in this directory (all content is in `req/` and `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [req/](req/AGENTS.md) | Create/update board post and comment request DTOs |
| [res/](res/AGENTS.md) | Board/comment detail, list, hot-board, create/update response DTOs |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` / `Res<Action><Entity>Dto` naming convention under `req/`/`res/`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; response DTOs typically expose `boardId`/`commentId`, `title`/`content`, `username`, timestamps, and `boardType`.

## Dependencies

### Internal
Maps from `../../domain/board/entity/*` (Board, Comment, Answer, Question). Used in `../../controller/` board/comment endpoints and `../../application/` facades.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
