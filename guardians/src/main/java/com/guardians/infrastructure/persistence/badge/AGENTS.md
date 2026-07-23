<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# badge

## Purpose
JPA persistence adapters for badges and per-user earned badges.

## Key Files
| File | Description |
|------|-------------|
| `BadgeAdapter.java` | Implements `domain/badge/port/BadgePort`. `findByName(String)`, `findAll()` — delegates to `JpaBadgeRepository`. |
| `JpaBadgeRepository.java` | `extends JpaRepository<Badge, Long>` with a `findByName` derived query. |
| `UserBadgeAdapter.java` | Implements the corresponding user-badge port — tracks which badges a given user has earned. |
| `JpaUserBadgeRepository.java` | `extends JpaRepository<UserBadge, Long>` (or similar join entity) for earned-badge lookups. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep `*Adapter` classes thin — delegate straight to the `Jpa*Repository`; put earned/not-earned business logic (used to build `dto/badge/res/ResUserBadgeDto.earned`) in `../../../domain/badge/service` or `../../../application`, not here.

### Testing Requirements
No dedicated tests; `@DataJpaTest` slice tests would be reasonable candidates.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`.

## Dependencies

### Internal
Implements `../../../domain/badge/port/BadgePort` (and the user-badge equivalent). Backs `../../../dto/badge/res/ResUserBadgeDto` construction in the application layer.

### External
Spring Data JPA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
