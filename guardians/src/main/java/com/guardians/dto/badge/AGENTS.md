<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# badge

## Purpose
DTOs for the badge/achievement feature. Only has response DTOs (no request DTOs — badges are earned automatically, not created via user input).

## Key Files
None directly in this directory (all content is in `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [res/](res/AGENTS.md) | `ResUserBadgeDto` — a badge with the current user's earned/not-earned state |

## For AI Agents

### Working In This Directory
Follow the `dto/` package convention: response DTOs live under `res/` even when there's no corresponding `req/` package.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder` plain Lombok DTOs.

## Dependencies

### Internal
Maps from `../../domain/badge/entity/Badge` and user-badge earned state. Used in `../../controller/` badge endpoints and `../mypage/` badge lists.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
