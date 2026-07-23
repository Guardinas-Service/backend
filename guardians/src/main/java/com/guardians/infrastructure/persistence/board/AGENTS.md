<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# board

## Purpose
JPA persistence adapters for the community board feature: board posts, comments, board likes, and Q&A questions/answers (both Q&A and the general board share this persistence package).

## Key Files
| File | Description |
|------|-------------|
| `BoardAdapter.java` / `JpaBoardRepository.java` | Board post CRUD, list/detail queries. |
| `CommentAdapter.java` / `JpaCommentRepository.java` | Comment CRUD scoped to a board post. |
| `BoardLikeAdapter.java` / `JpaBoardLikeRepository.java` | Per-user board-post like tracking (backs `ResBoardDetailDto.liked`). |
| `QuestionAdapter.java` / `JpaQuestionRepository.java` | Q&A question CRUD, list/detail queries. |
| `AnswerAdapter.java` / `JpaAnswerRepository.java` | Q&A answer CRUD scoped to a question. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep `*Adapter` classes thin — delegate straight to the corresponding `Jpa*Repository`; hot-board scoring (`ResHotBoardDto.score`) and other aggregation belongs in `../../../domain/board/service` or `../../../application`, not here.

### Testing Requirements
No dedicated tests; `@DataJpaTest` slice tests would be reasonable candidates.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`.

## Dependencies

### Internal
Implements the various `../../../domain/board/port/*` interfaces. Backs `../../../dto/board/res/*`, `../../../dto/question/res/*`, `../../../dto/mypage/res/ResBoardDto` construction.

### External
Spring Data JPA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
