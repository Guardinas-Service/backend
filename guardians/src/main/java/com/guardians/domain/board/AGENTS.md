<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# board

## Purpose
Community board domain: posts, comments, likes, and a separate Question/Answer (Q&A) pair tied to specific wargames. No domain service — behavior lives on entities and orchestration in `application.board.{BoardFacade,QnaFacade}`.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [entity/](entity/AGENTS.md) | `Board`, `Comment`, `BoardLike`, `BoardType`, `Question`, `Answer` |
| [port/](port/AGENTS.md) | `BoardPort`, `BoardLikePort`, `CommentPort`, `QuestionPort`, `AnswerPort`, `CommentCountProjection` |

## For AI Agents

### Working In This Directory
Note that `port/CommentCountProjection` lives directly under `port/` rather than being absorbed into `CommentPort` — `REFACTORING_REPORT.md` §8.1 flags this projection interface as slightly misplaced/a naming leftover (it was `domain/board/repository/CommentCountRepository` pre-refactor) but functionally correct; treat it as a query-result projection type, not a repository.

### Testing Requirements
No domain-level tests currently exist.

### Common Patterns
See `entity/AGENTS.md` and `port/AGENTS.md`.

## Dependencies

### Internal
`domain.user.entity.User` (author references), `domain.wargame.entity.Wargame` (Question association).

### External
Jakarta Persistence.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
