<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# port

## Purpose
Outbound port interface for the job domain, implemented by `infrastructure.persistence.job.JobAdapter`.

## Key Files
| File | Description |
|------|--------------|
| `JobPort.java` | Lookup/persistence operations for `Job` postings. |

## For AI Agents

### Working In This Directory
Single-interface package — add new query methods here, then implement in `infrastructure.persistence.job.JobAdapter` (see `../../../infrastructure/persistence/job/AGENTS.md`).

### Testing Requirements
No port-level tests; the interface has no behavior to unit test directly.

### Common Patterns
Interface-per-aggregate, implemented 1:1 by `JobAdapter`.

## Dependencies

### Internal
References `../entity.Job`.

### External
None (plain Java interface).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
