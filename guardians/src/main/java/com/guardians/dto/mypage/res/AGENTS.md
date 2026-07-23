<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for the "my page" user profile/activity aggregate views.

## Key Files
| File | Description |
|------|-------------|
| `ResProfileDto.java` | `{ userId, username, email, profileImageUrl }` — basic profile summary. |
| `ResUserStatsDto.java` | `{ score, rank, tier, solvedCount }` — headline stats shown on the profile. |
| `ResRankDto.java` | `{ userId, username, score, totalSolved, rank, userProfileUrl }` — leaderboard row. |
| `ResSolvedDto.java` | `{ solvedList: List<SolvedInfo{wargameId, title, category, score, solvedAt}> }` — solved-wargame history. |
| `ResBookmarkDto.java` | `{ bookmarks: List<BookmarkInfo{wargameId, title}> }` — bookmarked wargames. |
| `ResBoardDto.java` | `{ boards: List<BoardInfo{boardId, title, content, boardType, createdAt, likeCount}> }` — the user's own posts. |
| `ResReviewDto.java` | `{ reviews: List<ReviewDto{id, content, wargameTitle, createdAt}> }` — the user's wargame reviews. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
List-shaped DTOs nest a static inner `@Builder` class (`SolvedInfo`, `BookmarkInfo`, `BoardInfo`, `ReviewDto`) rather than a top-level DTO — follow that pattern for new mypage list endpoints.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`, nested static row classes, `createdAt`/`solvedAt` often stored as pre-formatted `String` (not `LocalDateTime`) in these particular DTOs — check the specific field type before reusing.

## Dependencies

### Internal
Aggregates `../../../domain/user`, `../../../domain/board`, `../../../domain/wargame` entities. Used in `../../../controller/` mypage endpoints.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
