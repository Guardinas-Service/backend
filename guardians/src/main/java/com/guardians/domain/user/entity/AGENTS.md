<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# entity

## Purpose
JPA entities for the user domain — `User` is the most widely-referenced entity in the codebase, with `@OneToMany`/collection relations reaching into badge, board, and wargame entities.

## Key Files
| File | Description |
|------|--------------|
| `User.java` | `@Entity` — account record; holds collections into `UserBadge` (badge), `Board`/`Comment`/`Question`/`Answer` (board), and `Bookmark`/`Review`/`SolvedWargame`/`WargameLike` (wargame). |
| `UserStats.java` | `@Entity` — aggregate stats (score, solved count, rank data) for a `User`, kept as a separate table/entity from `User` itself. |
| `Role.java` | `enum` — authorization role (e.g. user/admin). |
| `Tier.java` | `enum` — user tier/rank classification. |

## For AI Agents

### Working In This Directory
`User` is imported by nearly every other domain package (`badge`, `board`, `wargame`) — changes to its fields or collection mappings have wide blast radius. Check `git grep "domain.user.entity.User"` equivalents before renaming fields.

### Testing Requirements
No entity-level tests currently exist.

### Common Patterns
Lombok `@Getter`/`@NoArgsConstructor`/`@Builder` on JPA entities; `User`/`UserStats` use Spring Data auditing (`@CreatedDate`/`@LastModifiedDate` via `AuditingEntityListener`).

## Dependencies

### Internal
Referenced by `domain.badge.entity.UserBadge`, `domain.board.entity.*`, `domain.wargame.entity.*`.

### External
Jakarta Persistence, Spring Data Commons (auditing), Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
