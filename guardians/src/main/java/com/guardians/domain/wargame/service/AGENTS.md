<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# service

## Purpose
Domain service holding pure wargame business logic that doesn't belong to an entity or a use case.

## Key Files
| File | Description |
|------|--------------|
| `WargameDomainService.java` | `@Component` — `isCorrectFlag(storedFlag, submittedFlag)`, a pure string-equality comparison used when a user submits a flag. |

## For AI Agents

### Working In This Directory
Keep this class pure/stateless — it has no dependencies today; if flag comparison logic grows (e.g. case-insensitivity, trimming), it belongs here rather than in `application.wargame.WargameFacade`.

### Testing Requirements
No tests currently exist. `isCorrectFlag` (pure string comparison, zero dependencies) is a trivial but real unit-test candidate.

### Common Patterns
`@Component`, no-arg pure methods — the simplest domain service in the codebase.

## Dependencies

### Internal
None.

### External
Spring (`@Component`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
