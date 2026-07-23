<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for creating/updating job postings.

## Key Files
| File | Description |
|------|-------------|
| `ReqCreateJobDto.java` | `{ companyName, title, description, location, employmentType, careerLevel, salary, deadline, sourceUrl }` — create a job posting. |
| `ReqUpdateJobDto.java` | `{ title, description, salary, deadline, isActive }` — partial update of a job posting (note: narrower field set than create — company/location/type aren't editable post-creation). |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
`ReqUpdateJobDto.isActive` is a `Boolean` (boxed) so it can be left `null` to mean "don't change" vs. explicit `false`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` Lombok request DTOs.

## Dependencies

### Internal
Consumed by `../../../controller/` job endpoints, mapped to `../../../domain/job/entity/Job` in `../../../application/`.

### External
Lombok, Jakarta Validation, `java.time.LocalDate`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
