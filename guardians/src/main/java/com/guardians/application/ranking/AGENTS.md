<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# ranking

## Purpose
User activity/statistics aggregation: global leaderboard, per-user "my page" summaries, and dashboard chart data. Merges what were previously two separate services (`MypageService`, `DashboardService`) into one Facade because both repeatedly queried the same Ports for "user activity" data (see `REFACTORING_REPORT.md` §6.5).

## Key Files
| File | Description |
|------|--------------|
| RankingFacade.java | `@Service @RequiredArgsConstructor` (method-level `@Transactional(readOnly = true)`, no class-level default). Mypage: `getProfile`, `getSolvedProblems`, `getBookmarks`, `getBoards`, `getReviews`, `getRank`, `getAllRanks` (iterates `UserStatsPort.findAllWithUserOrderByScoreDesc()` to assign sequential ranks in Java), `getUserStats` (uses a DB window-function-backed `findUserRankByUserId`, per `PR_N1_SECURITY.md`), `updateAllUserSolvedCounts` (batch job style: `@Transactional` write, loops `Object[]` rows from `countSolvedCountByUser()`). Dashboard: `calculateRadarChart` (per-category normalized score using a `score × (1 + ln(count))` formula against the max possible per category), `getSolvedTimeline`, `getScoreTrend` (groups solved wargames by date, sums score per day) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `getAllRanks` computes rank by sequential iteration in application code (`currentRank++`), while `getUserStats` uses a SQL window function (`RANK() OVER (...)`) via `UserStatsPort.findUserRankByUserId`. These two ranking mechanisms could disagree under concurrent score updates — if consistency between the leaderboard and a single user's rank becomes an issue, unify on the window-function approach.
- `calculateRadarChart` derives its category list from `CategoryPort.findAll()` (the `categories` table), so radar axes follow whatever categories exist — no manual sync needed. This previously was a hardcoded `List.of("Web", "Crypto", "Forensic", "BruteForce", "SourceLeak")` that had to be kept in step with the (now deleted) `CategoryType` enum; that hazard is resolved. Note the chart shows an axis at 0 for a category with no wargames.
- `updateAllUserSolvedCounts` looks like a maintenance/batch operation (not obviously wired to a scheduler in this package) — check `config/` or an external cron/Jenkins job before assuming it runs automatically.

### Testing Requirements
No dedicated unit tests.

### Common Patterns
Read-heavy aggregation across many Ports (`UserPort`, `UserStatsPort`, `SolvedWargamePort`, `BookmarkPort`, `BoardPort`, `ReviewPort`, `WargamePort`) — this Facade has the widest dependency footprint in `application/`.

## Dependencies

### Internal
`domain.user.port.{UserPort,UserStatsPort}`, `domain.board.port.BoardPort`, `domain.wargame.port.{SolvedWargamePort,BookmarkPort,ReviewPort,WargamePort}`, `dto.mypage.res.*`, `dto.dashboard.*`.

### External
None beyond Spring.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
