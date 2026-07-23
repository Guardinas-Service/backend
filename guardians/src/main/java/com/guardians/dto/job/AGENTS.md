<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# job

## Purpose
Request and response DTOs for the security job-posting board feature.

## Key Files
None directly in this directory (all content is in `req/` and `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [req/](req/AGENTS.md) | Create/update job posting request DTOs |
| [res/](res/AGENTS.md) | Job posting detail/list response DTOs |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` / `Res<Action><Entity>Dto` naming convention under `req/`/`res/`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; job DTOs carry `companyName`, `title`, `description`, `location`, `employmentType`, `careerLevel`, `salary`, `deadline` (LocalDate), `sourceUrl` (external listing link).

## Dependencies

### Internal
Maps from `../../domain/job/entity/Job`. Used in `../../controller/` job endpoints.

### External
Lombok, Jakarta Validation, `java.time.LocalDate`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
