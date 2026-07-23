<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# entity

## Purpose
JPA entities for the badge domain: badge definitions and the join entity recording which user owns which badge.

## Key Files
| File | Description |
|------|--------------|
| `Badge.java` | `@Entity` — a badge definition (name, description, icon). |
| `UserBadge.java` | `@Entity` — join entity linking a `User` (`domain.user.entity.User`) to a `Badge`, recording award time. |
| `BadgeType.java` | `enum` — badge type constants; `Badge.name` is expected to match `BadgeType.getDisplayName()`. |

## For AI Agents

### Working In This Directory
Adding a new badge type means adding a `BadgeType` constant here, then seeding a matching `Badge` row and wiring the award condition in `application.badge.BadgeFacade` — see `../AGENTS.md`.

### Testing Requirements
No entity-level tests currently exist.

### Common Patterns
Lombok `@Getter`/`@NoArgsConstructor`/`@Builder` on JPA entities, consistent with the rest of `domain/*/entity`.

## Dependencies

### Internal
`UserBadge` references `domain.user.entity.User`.

### External
Jakarta Persistence, Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
