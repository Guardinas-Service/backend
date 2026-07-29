<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# wargame

## Purpose
The core CTF-challenge domain: wargames, flags, solve records, bookmarks, likes, reviews, and categories, plus the `KubernetesPodPort` contract for provisioning per-user challenge/attack-box instances. The widest domain package in the codebase (9 entities, 9 ports).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [entity/](entity/AGENTS.md) | `Wargame`, `WargameFlag`, `SolvedWargame`(+`SolvedWargameId`), `Bookmark`(+`BookmarkId`), `WargameLike`, `Review`, `Category`, `Difficulty`, `RunningPod`(+`PodType`) |
| [port/](port/AGENTS.md) | `WargamePort`, `WargameFlagPort`, `SolvedWargamePort`, `BookmarkPort`, `WargameLikePort`, `ReviewPort`, `CategoryPort`, `KubernetesPodPort`, plus result-carrier types `HotWargameResult`, `PodStatus`, `RunningPodInfo` |
| [service/](service/AGENTS.md) | `WargameDomainService` — flag-correctness comparison |

## For AI Agents

### Working In This Directory
- `KubernetesPodPort` is the one port in the whole codebase whose implementation talks to an external orchestration system rather than a database — see `infrastructure.kubernetes.KubernetesPodAdapter`. Treat pod lifecycle (create/delete/status) as a domain-level operation ("start a challenge instance for this user") even though its implementation is entirely infrastructure-specific.
- `WargameFlag` is a separate entity/table from `Wargame` (`@OneToOne`) specifically so the correct flag value isn't included in the normal wargame read path (`ResWargameListDto` never exposes it) — only `WargameFacade.getWargameFlag` (admin-gated) and `submitFlag` (compares, never returns) touch it.
- `WargamePort`/`SolvedWargamePort` return `org.springframework.data.domain.Page` for some queries — an accepted `spring-data-commons` dependency, see `../AGENTS.md` for the nuance.

### Testing Requirements
No domain-level tests currently exist. `WargameDomainService.isCorrectFlag` (pure string comparison) is a trivial but real unit-test candidate.

### Common Patterns
See `entity/AGENTS.md`, `port/AGENTS.md`, `service/AGENTS.md`. Composite-key entities (`Bookmark`+`BookmarkId`, `SolvedWargame`+`SolvedWargameId`) use `@IdClass` rather than `@EmbeddedId`.

## Dependencies

### Internal
`domain.user.entity.User` (solver/reviewer/liker references), `domain.board.entity.Question` (wargame-linked Q&A).

### External
Jakarta Persistence; `KubernetesPodPort` implementation depends on fabric8 `kubernetes-client` (isolated to `infrastructure/`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
