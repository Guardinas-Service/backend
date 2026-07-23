<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# port

## Purpose
Outbound port interfaces for the board domain, implemented by `infrastructure.persistence.board` adapters.

## Key Files
| File | Description |
|------|--------------|
| `BoardPort.java` | Lookup/persistence operations for `Board` posts (including `BoardType` filtering). |
| `CommentPort.java` | Lookup/persistence operations for `Comment`. |
| `BoardLikePort.java` | Lookup/persistence operations for `BoardLike`. |
| `QuestionPort.java` | Lookup/persistence operations for `Question`. |
| `AnswerPort.java` | Lookup/persistence operations for `Answer`. |
| `CommentCountProjection.java` | JPA interface projection (not an aggregate port) — a `(boardId, commentCount)` shape used by `BoardPort`/`CommentPort` aggregate-count queries. |

## For AI Agents

### Working In This Directory
`CommentCountProjection` is a Spring Data projection interface, not a domain aggregate port — don't confuse it with the other files when adding new query methods.

### Testing Requirements
No port-level tests; ports are interfaces with no behavior to unit test directly.

### Common Patterns
Interface-per-aggregate, implemented 1:1 by a `*Adapter` in `infrastructure/persistence/board`.

## Dependencies

### Internal
References `../entity` types (`Board`, `Comment`, `BoardLike`, `Question`, `Answer`, `BoardType`).

### External
None (plain Java interfaces; `CommentCountProjection` follows the Spring Data JPA interface-projection convention).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
