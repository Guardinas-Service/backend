<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for job postings.

## Key Files
| File | Description |
|------|-------------|
| `ResJobDto.java` | Full job posting detail. |
| `ResJobListDto.java` | `{ jobId, title, companyName, location, employmentType, deadline, careerLevel, sourceUrl }` — job list-row summary. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Response DTOs should provide a `fromEntity(...)` factory rather than exposing setters, per the parent `dto/` convention.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`.

## Dependencies

### Internal
Maps from `../../../domain/job/entity/Job`. Used in `../../../controller/` job endpoints.

### External
Lombok, `java.time.LocalDate`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
