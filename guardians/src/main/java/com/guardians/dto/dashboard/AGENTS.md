<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# dashboard

## Purpose
Response DTOs for the user's progress dashboard (charts). No request DTOs and no `req`/`res` split — these are read-only aggregate views computed from wargame-solve history.

## Key Files
| File | Description |
|------|-------------|
| `ResRadarChartDto.java` | `{ scores: List<CategoryScore{category, normalizedScore}> }` — per-category radar chart of normalized skill scores. |
| `ResScoreTrendDto.java` | Score-over-time trend line data. |
| `ResSolvedTimelineDto.java` | `{ category, name, date }` — one solved-wargame event for a timeline/calendar view (`date` is `yyyy-MM-dd`). |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
These DTOs are pure aggregation output — nested static classes (like `CategoryScore`) are used for chart-point shapes instead of separate top-level files. Keep new chart DTOs consistent with that.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests / dashboard service tests.

### Common Patterns
`@Getter @Builder @NoArgsConstructor @AllArgsConstructor`, nested static `@Builder` classes for chart data points.

## Dependencies

### Internal
Built by dashboard aggregation logic in `../../application/` or `../../domain/*/service` from solved-wargame/user-stats data.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
