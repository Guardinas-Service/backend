<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for Q&A questions.

## Key Files
| File | Description |
|------|-------------|
| `ResQuestionDetailDto.java` | `{ id, title, content, username, userId, wargameId, wargameTitle, profileImageUrl, createdAt, updatedAt, viewCount }` — full question detail. |
| `ResQuestionListDto.java` | `{ id, title, content, username, wargameId, wargameTitle, profileImageUrl, createdAt, viewCount }` — question list-row summary. |
| `ResCreateQuestionDto.java` | `{ id, title }` — echoes the created question. |
| `ResUpdateQuestionDto.java` | `{ id, title }` — echoes the updated question. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Note `ResQuestionDetailDto.userId` is typed `String`, not `Long` — check the field type before assuming consistency with other DTOs.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; response DTOs should provide a `fromEntity(...)` factory per the parent `dto/` convention.

## Dependencies

### Internal
Maps from `../../../domain/board/entity/Question`. Used in `../../../controller/` Q&A endpoints.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
