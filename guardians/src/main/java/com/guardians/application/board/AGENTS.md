<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# board

## Purpose
Two related but separate use-case groups: the general community board (+ comments) and the wargame-specific Q&A board (question/answer, tied to a `Wargame`).

## Key Files
| File | Description |
|------|--------------|
| BoardFacade.java | `@Service @Transactional(readOnly = true)`. Board CRUD (`createBoard`, `getBoardList` with optional keyword search, `getBoardDetail` — increments view count, `updateBoard`/`deleteBoard` with owner check), like toggle (`toggleLike`), hot-boards (`getHotBoards`, backed by a DB-side top-10 query rather than in-memory sort — see `../../../../../../../PR/PR_N1_SECURITY.md`), and comment CRUD (`createComment`, `getCommentsByBoard`, `updateComment`/`deleteComment` with owner check). Comment counts are joined in bulk via `CommentPort.countCommentsByBoard()` and merged into `ResBoardListDto` rather than N+1 queried per board |
| QnaFacade.java | `@Service @Transactional(readOnly = true)`. Question CRUD tied to a `Wargame` (`createQuestion` requires an existing wargame), `getQuestionList`/`getQuestionsByWargame`, `getQuestionDetail` (increments view count), owner-checked `updateQuestion`/`deleteQuestion`, plus nested Answer CRUD (`createAnswer`, `getAnswerListByQuestion`, owner-checked `updateAnswer`/`deleteAnswer`), and `getWargameTitles()` (for a wargame picker dropdown) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- Ownership checks are manual (`if (!x.getUser().getId().equals(userId)) throw new CustomException(ErrorCode.UNAUTHORIZED)`), repeated per method rather than centralized — if adding a new owner-gated method, copy this exact pattern for consistency, or consider extracting it to `domain.user.service.UserDomainService.validateSameUser` (already used elsewhere in `application.user.UserFacade`) for consistency.
- `BoardFacade.increaseViewCount` throws `jakarta.persistence.EntityNotFoundException` instead of `CustomException` — this is a known inconsistency called out in `REFACTORING_REPORT.md` §2.1 (predates the refactor and was not fixed). Prefer `CustomException`+`ErrorCode` for any new code; be aware of this one exception when handling errors from this method.
- `toBoardListDtos` is a private `@Transactional`-annotated helper — note that `@Transactional` on a private method has no effect under Spring's proxy-based AOP (self-invocation bypasses the proxy), so it's effectively relying on the caller's transaction; don't rely on this annotation actually doing anything for a private method when writing similar code elsewhere.

### Testing Requirements
No dedicated unit tests for either Facade.

### Common Patterns
Owner-check-then-mutate; DB-side aggregation over in-memory looping (a direct outcome of the N+1 fixes in `PR_N1_SECURITY.md`).

## Dependencies

### Internal
`domain.board.port.{BoardPort,BoardLikePort,CommentPort,QuestionPort,AnswerPort}`, `domain.user.port.UserPort`, `domain.wargame.port.WargamePort` (QnaFacade only), `dto.board.*`, `dto.answer.*`, `dto.question.*`.

### External
None beyond Spring.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
