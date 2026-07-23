<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# job

## Purpose
Job posting management — the simplest complete Facade in the codebase, useful as a template for a brand-new single-entity domain.

## Key Files
| File | Description |
|------|--------------|
| JobFacade.java | `@Service @Transactional(readOnly = true)`. `verifyAdmin(userId)` (throws `CustomException` if not admin — called by controller before write ops), `createJob(...)`, `getJobDetail(jobId)` (active jobs only), `getJobList()` (active + not-past-deadline), `updateJob(...)`, `deleteJob(jobId)` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
This is a good reference implementation for adding a new simple CRUD domain: one entity (`domain.job.entity.Job`), one port (`domain.job.port.JobPort`), one adapter pair (`infrastructure.persistence.job.{JobAdapter,JpaJobRepository}`), one Facade, one controller, DTOs split into `dto.job.req`/`dto.job.res`.

### Testing Requirements
No dedicated unit tests. `JobControllerTest` exists at the controller level.

### Common Patterns
`verifyAdmin` as an explicit pre-check method rather than a `SessionUtil.requireAdmin` call at the controller — worth checking `controller.JobController` to see exactly where the admin check happens for this domain vs. others (most other domains gate admin access purely at the controller via `SessionUtil.requireAdmin`).

## Dependencies

### Internal
`domain.job.port.JobPort`, `domain.user.port.UserPort`, `dto.job.res.{ResJobDto,ResJobListDto}`.

### External
None beyond Spring.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
