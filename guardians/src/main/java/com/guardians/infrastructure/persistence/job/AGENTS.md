<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# job

## Purpose
JPA persistence adapter for job postings.

## Key Files
| File | Description |
|------|-------------|
| `JobAdapter.java` | Implements `domain/job/port/JobPort`. Delegates to `JpaJobRepository`. |
| `JpaJobRepository.java` | `extends JpaRepository<Job, Long>`, likely with derived/`@Query` methods for active-listing filters and deadline sorting. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep `JobAdapter` thin — delegate straight to `JpaJobRepository`; put "active listing" filtering/business rules in `../../../domain/job/service` or `../../../application`, not here.

### Testing Requirements
No dedicated tests; a `@DataJpaTest` slice test would be a reasonable candidate.

### Common Patterns
`@Repository @RequiredArgsConstructor class JobAdapter implements JobPort { private final JpaJobRepository jpa; ... }`.

## Dependencies

### Internal
Implements `../../../domain/job/port/JobPort`. Backs `../../../dto/job/res/*` construction in the application layer.

### External
Spring Data JPA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
