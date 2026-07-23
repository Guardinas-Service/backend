<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for board posts and comments.

## Key Files
| File | Description |
|------|-------------|
| `ResBoardDetailDto.java` | `{ boardId, title, content, username, viewCount, likeCount, createdAt, updatedAt, boardType, userId, liked }` — full post detail including whether the current user liked it. |
| `ResBoardListDto.java` | `{ boardId, title, username, viewCount, likeCount, createdAt, boardType, commentCount }` — post list-row summary. |
| `ResHotBoardDto.java` | `{ id, title, boardType, likeCount, viewCount, score }` — trending-posts widget row, ranked by a computed `score`. |
| `ResCreateBoardDto.java` | `{ boardId, title, username, content }` — echoes the created post. |
| `ResUpdateBoardDto.java` | `{ boardId, title, content, username, updatedAt, boardType }` — echoes the updated post. |
| `ResCommentListDto.java` | `{ commentId, content, username, profileImageUrl, createdAt, updatedAt, userId }` — a comment row. |
| `ResCreateCommentDto.java` | `{ commentId, content, username }` — echoes the created comment. |
| `ResUpdateCommentDto.java` | `{ commentId, content, username, createdAt, updatedAt, userId }` — echoes the updated comment. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Response DTOs should provide a `fromEntity(...)` factory rather than exposing setters, per the parent `dto/` convention.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; `liked` is a per-request-user computed field (not persisted on the entity) set by the application layer.

## Dependencies

### Internal
Maps from `../../../domain/board/entity/Board` and `Comment`. Used in `../../../controller/` board/comment endpoints.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
