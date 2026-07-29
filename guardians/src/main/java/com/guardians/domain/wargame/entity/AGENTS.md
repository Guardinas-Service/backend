<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# entity

## Purpose
JPA entities for the wargame domain — the widest domain package in the codebase, covering challenges, flags, solve records, bookmarks, likes, reviews, and categories.

## Key Files
| File | Description |
|------|--------------|
| `Wargame.java` | `@Entity` — a CTF challenge; references `domain.board.entity.Question` for linked Q&A. |
| `WargameFlag.java` | `@Entity`, `@OneToOne` to `Wargame` — holds the correct flag value in a separate table so it isn't included in normal wargame read paths. |
| `SolvedWargame.java` / `SolvedWargameId.java` | `@Entity` with `@IdClass(SolvedWargameId.class)` — composite-key solve record for a `(User, Wargame)` pair. |
| `Bookmark.java` / `BookmarkId.java` | `@Entity` with `@IdClass(BookmarkId.class)` — composite-key bookmark record for a `(User, Wargame)` pair. |
| `WargameLike.java` | `@Entity implements Serializable` — like record for a `Wargame` by a `User`. |
| `Review.java` | `@Entity` — a review left by a `User` on a `Wargame`. |
| `Category.java` | `@Entity` — wargame category (`name` unique, `description`). The `categories` table is the single source of truth for the taxonomy; seeded on boot by `config/CategorySeeder`. The former `CategoryType` enum that mirrored these names in code has been deleted. |
| `Difficulty.java` | `enum` — challenge difficulty level. |

## For AI Agents

### Working In This Directory
- `WargameFlag` is deliberately split from `Wargame` so `ResWargameListDto` never exposes the flag value — only `application.wargame.WargameFacade.getWargameFlag` (admin-gated) and `submitFlag` (compares, never returns) should touch it.
- `Bookmark`+`BookmarkId` and `SolvedWargame`+`SolvedWargameId` use `@IdClass` (not `@EmbeddedId`) for their composite keys — follow the same pattern if adding another composite-key entity here.

### Testing Requirements
No entity-level tests currently exist.

### Common Patterns
Lombok `@Getter`/`@NoArgsConstructor`/`@Builder` JPA entities; composite keys via `@IdClass`.

## Dependencies

### Internal
References `domain.user.entity.User` (solver/reviewer/liker) and `domain.board.entity.Question` (wargame-linked Q&A).

### External
Jakarta Persistence, Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
