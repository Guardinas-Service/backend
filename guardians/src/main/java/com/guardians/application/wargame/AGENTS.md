<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# wargame

## Purpose
The largest and most complex Facade in the codebase: wargame CRUD, flag submission/scoring, bookmark/like toggles, reviews, hot-wargames ranking, and on-demand per-user Kubernetes pod lifecycle for both the challenge instance and a shared "Kali Linux" attack-box instance.

## Key Files
| File | Description |
|------|--------------|
| WargameFacade.java | `@Service @Transactional(readOnly = true)`. `createWargame`/`deleteWargame` (admin-only, admin check re-verified against DB via `UserPort` rather than trusting the session role directly), `getWargameList`/`getWargameById` (annotate each wargame with the requesting user's solved/bookmarked/liked state), `submitFlag` (delegates correctness check to `WargameDomainService.isCorrectFlag`, on first correct solve: records `SolvedWargame`, updates `UserStats` solved count and score, then calls `BadgeFacade.checkAndAssignFirstBloodBadge` + `checkAndAssignBadges`), `toggleBookmark`/`toggleLike`, review CRUD (`getWargameReviews`, `createReview`, owner-checked `updateReview`/`deleteReview`), `getHotWargames` (DB top-10 via `Pageable`), `getActiveUsersByWargame` (parses live pod names from `KubernetesPodPort` to resolve active users), `getWargameFlag` (admin-only flag reveal), and pod lifecycle methods (`startWargamePod`/`stopWargamePod`/`getWargamePodStatus`, `startKaliPod`/`stopKaliPod`/`getKaliPodStatus`) — pod names follow the convention `wargame-<userId>-<wargameId>` / `kali-<userId>` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- This Facade injects `BadgeFacade` directly — an intentional cross-domain dependency documented inline in the source as a trade-off ("배지 로직을 WargameFacade에 중복하는 것보다 BadgeFacade 의존이 낫다" — "depending on BadgeFacade is better than duplicating badge logic in WargameFacade"), with a suggested future improvement of a domain event (`FlagSubmittedEvent`) to decouple them. Keep this in mind before adding more cross-Facade calls elsewhere in the codebase — prefer this documented pattern over silently duplicating logic.
- Admin checks here re-fetch the `User` from the DB and check `user.isAdmin()` rather than trusting the session `role` string directly (`REFACTORING_REPORT.md` §8.4 calls this out as a deliberate security pattern — don't "simplify" it to a raw `SessionUtil.requireAdmin` session-role check without preserving the DB re-verification, unless you also update `KubernetesPodAdapter`/other admin paths consistently).
- Pod name parsing (`getActiveUsersByWargame`) is done via `String.split("-")` on convention-based names — if the naming convention changes, this parsing breaks silently (catches `NumberFormatException`/`ArrayIndexOutOfBoundsException` and skips malformed entries rather than failing loudly).
- `WARGAME_NAMESPACE = "ns-wargame"` is a hardcoded constant — the actual K8s namespace used for all wargame/Kali pods.

### Testing Requirements
No dedicated unit tests for this Facade. The one existing test at the controller level (`WargameControllerTest`) is stale — see `../../../../../test/java/com/guardians/controller/AGENTS.md`.

### Common Patterns
Widest Port dependency list in the codebase (8 ports + `UserPort`/`UserStatsPort` + `WargameDomainService` + `BadgeFacade`); "verify admin against DB" pattern for privileged operations; delegates all container-orchestration mechanics to `KubernetesPodPort`, keeping this Facade free of fabric8-specific code.

## Dependencies

### Internal
`domain.wargame.port.*` (all 8), `domain.wargame.service.WargameDomainService`, `domain.user.port.{UserPort,UserStatsPort}`, `application.badge.BadgeFacade`, `dto.wargame.res.*`.

### External
None directly (Kubernetes specifics are isolated in `infrastructure.kubernetes.KubernetesPodAdapter`, referenced only via `KubernetesPodPort`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
