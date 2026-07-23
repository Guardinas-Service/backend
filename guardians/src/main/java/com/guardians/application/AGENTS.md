<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# application

## Purpose
The use-case orchestration layer ("application layer" in hexagonal architecture terms). Each `*Facade` class owns transaction boundaries and coordinates one or more domain Ports and domain services to fulfill a use case invoked by a controller. Controllers depend only on these Facades, never directly on `domain` Ports or `infrastructure` Adapters.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [auth/](auth/AGENTS.md) | `AuthFacade` — thin wrapper around `EmailVerificationPort` |
| [badge/](badge/AGENTS.md) | `BadgeFacade` — badge listing and condition-based auto-award logic |
| [board/](board/AGENTS.md) | `BoardFacade` (community board + comments) and `QnaFacade` (question/answer) |
| [job/](job/AGENTS.md) | `JobFacade` — job posting CRUD |
| [ranking/](ranking/AGENTS.md) | `RankingFacade` — leaderboard, mypage aggregates, and dashboard charts (merged from former Mypage/Dashboard services) |
| [user/](user/AGENTS.md) | `UserFacade` — signup/login/profile/password management |
| [wargame/](wargame/AGENTS.md) | `WargameFacade` — wargame CRUD, flag submission, bookmarks/likes, reviews, K8s pod lifecycle |

## For AI Agents

### Working In This Directory
- Every Facade is `@Service @RequiredArgsConstructor`, defaults to class-level `@Transactional(readOnly = true)`, and marks individual write methods `@Transactional`.
- Facades depend on `domain/*/port` interfaces (never JPA repositories or other infra types directly) and may depend on other Facades when a use case spans domains (e.g. `WargameFacade` injects `BadgeFacade` to trigger badge checks after a correct flag submission — see the code comment in `WargameFacade` explaining this as an accepted trade-off pending a future domain-event mechanism).
- Do not put entity-level invariants here (e.g. "like count can't go negative") — that belongs on the entity itself (`domain/*/entity`). Do not put multi-entity business rules that don't need transaction coordination here either — those belong in a `domain/*/service` domain service (see `WargameDomainService.isCorrectFlag`, `UserDomainService.validateDuplicate`).

### Testing Requirements
No dedicated unit tests currently exist for any Facade class — they are exercised indirectly by controller tests, which mock the Facade rather than test it directly. Facades are good unit-test candidates since their Port dependencies are plain interfaces, easily mocked.

### Common Patterns
Constructor injection of Port interfaces + domain services; orchestration methods that: load entities via Port `findById`/throw `CustomException`, mutate via entity methods, persist via Port `save`, map to a `dto/*/res` DTO via static `fromEntity(...)`.

## Dependencies

### Internal
`domain/*/port`, `domain/*/service`, `domain/*/entity`, `dto/*`, `exception/*`. Called exclusively by `../controller/`.

### External
Spring (`@Service`, `@Transactional`), Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
