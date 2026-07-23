<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# mypage

## Purpose
"My page" aggregate response DTOs — read-only user profile/activity views. No request DTOs since this feature only surfaces existing data (profile edits go through `../user/req`).

## Key Files
None directly in this directory (all content is in `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [res/](res/AGENTS.md) | Profile, solved-wargames, bookmarks, boards, reviews, rank, and stats response DTOs |

## For AI Agents

### Working In This Directory
Follow the `dto/` package convention: response DTOs live under `res/` even when there's no corresponding `req/` package.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; list-shaped responses wrap a nested static `@Builder` "row" class (e.g. `ResBoardDto.BoardInfo`) inside a `List<...>` field rather than returning a bare list.

## Dependencies

### Internal
Aggregates data from `../../domain/user`, `../../domain/board`, `../../domain/wargame` entities. Used in `../../controller/` mypage endpoints.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
