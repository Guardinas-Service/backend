<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# dto

## Purpose
Request and response DTOs for the REST API, grouped by feature. Response DTOs (`Res*Dto`) typically carry a static `fromEntity(...)` factory method that maps a domain entity to the wire shape; request DTOs (`Req*Dto`) carry Jakarta Validation annotations (`@Valid` is applied at the controller). Also includes the shared response envelope (`common/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [admin/](admin/AGENTS.md) | `HealthCheckResponse` |
| [answer/](answer/AGENTS.md) | Q&A answer req/res DTOs |
| [badge/](badge/AGENTS.md) | `ResUserBadgeDto` |
| [board/](board/AGENTS.md) | Board + comment req/res DTOs |
| [common/](common/AGENTS.md) | `ResWrapper`, `SuccessResult`, `ListResult`, `ErrorResult` — the shared API envelope used by every controller |
| [dashboard/](dashboard/AGENTS.md) | Radar chart, score trend, solved timeline res DTOs |
| [job/](job/AGENTS.md) | Job posting req/res DTOs |
| [mypage/](mypage/AGENTS.md) | "My page" aggregate res DTOs (profile, solved, bookmarks, boards, reviews, rank, stats) |
| [question/](question/AGENTS.md) | Q&A question req/res DTOs |
| [user/](user/AGENTS.md) | User signup/login/update req/res DTOs |
| [wargame/](wargame/AGENTS.md) | Wargame CRUD, flag submission, review, pod status req/res DTOs |

## For AI Agents

### Working In This Directory
- Follow the existing naming convention strictly: `Req<Action><Entity>Dto` under a `req/` package, `Res<Action><Entity>Dto` under a `res/` package (a few single-purpose DTOs like `ResHotBoardDto` skip the nested `req`/`res` split when a feature only has one direction).
- Response DTOs should provide a `public static Res...Dto fromEntity(Entity e, ...)` factory rather than exposing a mutable no-arg constructor + setters for controllers/Facades to populate.
- These are plain Lombok `@Getter @Builder` classes (occasionally `@Setter` on request DTOs so Jackson can bind incoming JSON) — no MapStruct-generated mappers are actually used despite `config/MapperConfig` existing.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`; static `fromEntity` factories on response DTOs; Jakarta Validation annotations (`@NotBlank`, `@Valid`, etc. — verify per-field in a given DTO) on request DTOs.

## Dependencies

### Internal
Response DTOs reference `domain/*/entity` types in their `fromEntity` mapping. Used throughout `../controller/` and `../application/`.

### External
Lombok, Jakarta Validation, Jackson (implicit, via Spring MVC serialization), Swagger `@Schema` annotations (used on `common/ResWrapper`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
