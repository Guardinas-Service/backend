<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# admin

## Purpose
DTOs for admin/operational endpoints.

## Key Files
| File | Description |
|------|--------------|
| `HealthCheckResponse.java` | Response shape for the health-check endpoint. |

## For AI Agents

### Working In This Directory
Small, single-purpose package — no `req`/`res` split since there's only one DTO.

### Testing Requirements
No dedicated tests; exercised via controller tests if present.

### Common Patterns
Plain response DTO, no `fromEntity` factory (not entity-backed).

## Dependencies

### Internal
None.

### External
None beyond Lombok/Jackson conventions shared across `dto/`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
