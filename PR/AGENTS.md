<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# PR

## Purpose
Archived, filled-out pull request descriptions (Korean) documenting significant past refactors. These are historical records, not active planning docs — useful for understanding why certain design decisions were made.

## Key Files
| File | Description |
|------|--------------|
| PR_DOMAIN_SERVICE_REFACTOR.md | PR description for moving business logic from anemic services into rich domain entities (e.g. `Board.update()`, `addLike`), adopting `@Transactional(readOnly = true)` by default, and relying on JPA dirty checking instead of explicit `save()` calls |
| PR_N1_SECURITY.md | PR description for fixing N+1 query problems (`BoardServiceImpl.getHotBoards()`, `MypageServiceImpl.getUserStats()` via a PostgreSQL window function, `BadgeServiceImpl.checkAndAssignBadges()`), enabling CSRF protection in `SecurityConfig` with cookie-based tokens, and fixing a `Collections.frequency(Set, element)` badge-counting bug |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Treat these as historical/reference documents only — do not edit them to reflect current state. Note that both PRs reference class names (`BoardServiceImpl`, `MypageServiceImpl`, `BadgeServiceImpl`) from *before* the DDD/Facade refactor described in `../REFACTORING_REPORT.md`; those `*ServiceImpl` classes have since been replaced by `*Facade` classes in `guardians/src/main/java/com/guardians/application/`. The underlying fixes (hot-query optimization, window-function ranking, CSRF cookie handling) are now implemented in the corresponding `*Adapter`/`*Facade`/`SecurityConfig` classes.

### Testing Requirements
N/A — markdown only.

### Common Patterns
N/A.

## Dependencies

### Internal
Documents changes to `SecurityConfig`, board/mypage/badge query logic — see `guardians/src/main/java/com/guardians/config/AGENTS.md` and the relevant `application/` and `infrastructure/persistence/` subdirectories.

### External
None.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
