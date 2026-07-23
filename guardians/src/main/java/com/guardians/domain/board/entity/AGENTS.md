<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# entity

## Purpose
JPA entities for the board domain: free-board posts, comments, likes, and the Q&A pair (`Question`/`Answer`) that can optionally attach to a `Wargame`.

## Key Files
| File | Description |
|------|--------------|
| `Board.java` | `@Entity` — a free-board post, owned by a `User`. |
| `Comment.java` | `@Entity` — a comment on a `Board` post, owned by a `User`. |
| `BoardLike.java` | `@Entity` — like record for a `Board` post by a `User`. |
| `BoardType.java` | `enum` — board category/type constants. |
| `Question.java` | `@Entity` — a Q&A question, owned by a `User`, optionally linked to `domain.wargame.entity.Wargame`. |
| `Answer.java` | `@Entity` — an answer to a `Question`, owned by a `User`. |

## For AI Agents

### Working In This Directory
`Question` is the entity that ties the board domain to the wargame domain (`wargameId`/relation) — when working on wargame-linked Q&A, check both packages.

### Testing Requirements
No entity-level tests currently exist.

### Common Patterns
Lombok `@Getter`/`@NoArgsConstructor`/`@Builder` JPA entities; `@ManyToOne` to `User` for ownership on every entity here.

## Dependencies

### Internal
References `domain.user.entity.User`; `Question` references `domain.wargame.entity.Wargame`.

### External
Jakarta Persistence, Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
