<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# badge

## Purpose
Badge listing and automatic badge-award logic (achievements based on solve counts, category coverage, and streaks).

## Key Files
| File | Description |
|------|--------------|
| BadgeFacade.java | `@Service @RequiredArgsConstructor @Transactional(readOnly = true)`. `getAllBadgesWithUserStatus(userId)` (all badges + earned flag, triggers a badge check first), `getEarnedBadges(userId)`, `checkAndAssignBadges(user)` (evaluates every badge condition: 1+/5+ solves, 3+ HARD solves, 3+ solves per category × 5 categories, all-categories "Explorer" badge, 7-day solve streak — each condition checked against `SolvedWargamePort` aggregate queries and skipped if already owned), `checkAndAssignFirstBloodBadge(userId, wargameId)` (awards FIRST_BLOOD if this user was the first solver, using `findFirstSolverByWargameId` with a `PageRequest.of(0,1)`), `assignBadgeIfNeeded(userId, badgeType)` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `checkAndAssignBadges` and `checkAndAssignFirstBloodBadge` are called from `application.wargame.WargameFacade.submitFlag(...)` after a correct, first-time solve — this is a deliberate cross-Facade dependency (`WargameFacade` injects `BadgeFacade`) documented as a trade-off in `WargameFacade`'s source comments, pending a possible future domain-event refactor.
- Badge condition logic currently lives inline in this Facade (`checkAndAssignBadges`) rather than in a `domain.badge` domain service — `REFACTORING_REPORT.md` §6.5/§8 flags this as worth extracting into a `BadgePolicyEvaluator` domain service if badge rules change frequently. Consider that extraction if adding many new conditions here starts to feel unwieldy.
- Badge display names come from the `domain.badge.entity.BadgeType` enum (`getDisplayName()`), and `badges.name` rows must match them or `assignBadgeIfNeeded` throws.
- Category-mastery badges are **data-driven**: a badge targets a category via the nullable `Badge.category` FK, not via code. Adding a category needs no change here — just point a `Badge` row at it (`badges.category_id`). A badge with `category == null` is category-independent (BEGINNER, FIRST_BLOOD, …) and is skipped by the mastery loop. The old `CategoryType` enum that hardcoded this pairing has been deleted.
- `EXPLORER` means "solved ≥1 in every category that actually contains a wargame" (`WargamePort.findDistinctCategoryNames()`), **not** every row in `categories`. Empty categories are excluded deliberately — including them would make the badge permanently unearnable whenever a category exists with no challenges.

### Testing Requirements
No dedicated unit tests. `checkAndAssignBadges` has many independent branches (7+ conditions) and would benefit from Port-mock-based unit tests given its complexity.

### Common Patterns
Each condition follows: query an aggregate count from `SolvedWargamePort`, compare a threshold, skip if `owned` (a `Set<String>` of already-earned badge display names) contains it, else `assignBadgeIfNeeded`.

## Dependencies

### Internal
`domain.badge.port.{BadgePort,UserBadgePort}`, `domain.user.port.UserPort`, `domain.wargame.port.SolvedWargamePort`, `dto.badge.res.ResUserBadgeDto`.

### External
None beyond Spring.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
