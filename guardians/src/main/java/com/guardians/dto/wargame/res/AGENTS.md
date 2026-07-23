<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for wargames: listings, flag submission results, pod status, and reviews.

## Key Files
| File | Description |
|------|-------------|
| `ResWargameListDto.java` | Wargame list-row summary. |
| `ResHotWargameDto.java` | `{ wargameId, title, solveCount }` — trending-wargames widget row. |
| `PodStatusDto.java` | `{ status, url }` — Kubernetes pod status/access URL for a running wargame instance; note it uses `@Data` instead of `@Getter/@Builder` (the outlier in this package). |
| `ResSubmitFlagDto.java` | Result of a flag submission (correct/incorrect, points awarded). |
| `ResReviewListDto.java` | Wargame review list-row. |
| `ResUserStatusDto.java` | Current user's status on a wargame (e.g. solved/bookmarked/liked). |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
`PodStatusDto` deviates from the package's `@Getter @Builder` convention — it uses `@Data @AllArgsConstructor @NoArgsConstructor` because it's a simple mutable status poll response. Follow whichever pattern the specific file already uses rather than force-normalizing it.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder` (except `PodStatusDto`, see above).

## Dependencies

### Internal
Maps from `../../../domain/wargame/entity/*`. `PodStatusDto` is populated by `../../../infrastructure/kubernetes/KubernetesPodAdapter`. Used in `../../../controller/` wargame endpoints.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
