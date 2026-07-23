<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# port

## Purpose
Outbound port interfaces for the badge domain, implemented by `infrastructure.persistence.badge` adapters.

## Key Files
| File | Description |
|------|--------------|
| `BadgePort.java` | Lookup/persistence operations for `Badge` definitions. |
| `UserBadgePort.java` | Lookup/persistence operations for `UserBadge` (per-user badge ownership), keyed by `User`/`Badge`. |

## For AI Agents

### Working In This Directory
These are plain interfaces with no implementation — add a method here first, then implement it in the matching `infrastructure.persistence.badge.*Adapter` (see `../../../infrastructure/persistence/badge/AGENTS.md`).

### Testing Requirements
No port-level tests; ports are interfaces with no behavior to unit test directly.

### Common Patterns
Interface-per-aggregate, implemented 1:1 by a `*Adapter` in `infrastructure/persistence/badge`.

## Dependencies

### Internal
References `../entity` types (`Badge`, `UserBadge`) and `domain.user.entity.User`.

### External
None (plain Java interfaces).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
