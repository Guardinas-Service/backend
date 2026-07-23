<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# wargame

## Purpose
Request and response DTOs for the wargame (CTF challenge) feature: CRUD, flag submission, reviews, and live pod status.

## Key Files
None directly in this directory (all content is in `req/` and `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [req/](req/AGENTS.md) | Create wargame, submit flag, create/update review request DTOs |
| [res/](res/AGENTS.md) | Hot wargame, wargame list, pod status, flag submission, review list, user status response DTOs |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` / `Res<Action><Entity>Dto` naming convention under `req/`/`res/`. Flag values (`ReqSubmitFlagDto.flag`) are user-submitted secrets compared server-side — never echo the correct flag back in a response DTO.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; wargame creation DTOs reference `Difficulty` and `categoryId` enums/FKs from the wargame domain.

## Dependencies

### Internal
Maps from `../../domain/wargame/entity/*` (Wargame, Category, Review, WargameFlag). Used in `../../controller/` wargame endpoints and `../../infrastructure/kubernetes/` (pod status).

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
