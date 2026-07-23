<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# user

## Purpose
JPA persistence adapters for users and per-user aggregate stats (score/rank/tier used across dashboard and mypage features).

## Key Files
| File | Description |
|------|-------------|
| `UserAdapter.java` | Implements `domain/user/port/UserPort`. Delegates to `JpaUserRepository` (find by id/email/username, save, etc.). |
| `JpaUserRepository.java` | `extends JpaRepository<User, Long>` with derived queries (e.g. `findByEmail`, `findByUsername`). |
| `UserStatsAdapter.java` | Implements the user-stats port — score, rank, tier, solved-count aggregate lookups. |
| `JpaUserStatsRepository.java` | `extends JpaRepository<UserStats, Long>`, likely with ranking/leaderboard queries. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep `*Adapter` classes thin — delegate straight to the `Jpa*Repository`; rank computation and stats aggregation logic belongs in `../../../domain/user/service` or `../../../application`, not here.

### Testing Requirements
No dedicated tests; `@DataJpaTest` slice tests would be reasonable candidates, especially for any ranking queries.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`.

## Dependencies

### Internal
Implements `../../../domain/user/port/UserPort` (and the user-stats equivalent). Backs `../../../dto/user/res/*`, `../../../dto/mypage/res/ResRankDto`/`ResUserStatsDto` construction, and login flows in `../../../config/security/`.

### External
Spring Data JPA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
