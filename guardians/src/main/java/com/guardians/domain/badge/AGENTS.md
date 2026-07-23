<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# badge

## Purpose
Badge/achievement domain: badge definitions and per-user badge ownership records. No domain service — award-condition evaluation lives in `application.badge.BadgeFacade` (see that package's AGENTS.md for the note about a possible future extraction).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [entity/](entity/AGENTS.md) | `Badge`, `UserBadge`, `BadgeType` |
| [port/](port/AGENTS.md) | `BadgePort`, `UserBadgePort` |

## For AI Agents

### Working In This Directory
To add a new badge type: add a constant to `entity.BadgeType`, seed a corresponding `Badge` row (name must match `BadgeType.getDisplayName()`), and add the award condition to `application.badge.BadgeFacade.checkAndAssignBadges`.

### Testing Requirements
See `../../../../../../test/java/com/guardians/AGENTS.md` — no badge-specific tests currently exist.

### Common Patterns
See `entity/AGENTS.md` and `port/AGENTS.md`.

## Dependencies

### Internal
Referenced by `domain.user.entity.User` (`userBadges` collection), `domain.wargame.port.SolvedWargamePort` (badge condition queries).

### External
Jakarta Persistence.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
