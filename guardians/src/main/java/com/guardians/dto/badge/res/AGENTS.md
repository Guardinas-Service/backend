<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for the badge feature.

## Key Files
| File | Description |
|------|-------------|
| `ResUserBadgeDto.java` | `{ id, name, description, trueIconUrl, falseIconUrl, earned }` — a badge definition plus whether the current user has earned it. `trueIconUrl`/`falseIconUrl` let the frontend show a locked vs. unlocked icon without a second lookup. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep the `earned`-flag pattern (rather than filtering badges the user hasn't earned) if adding more badge-list endpoints — the frontend renders locked badges greyed out.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder @NoArgsConstructor @AllArgsConstructor`.

## Dependencies

### Internal
Populated from `../../../domain/badge/entity/Badge` and user-badge join data in `../../../application/`.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
