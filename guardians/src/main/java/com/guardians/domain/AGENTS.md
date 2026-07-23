<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# domain

## Purpose
The framework-agnostic core of the application (DDD "domain layer"). Each subpackage groups an `entity/` (JPA-annotated but otherwise pure business objects with behavior methods), a `port/` (interfaces defining data-access contracts with zero infrastructure dependency — no `JpaRepository`), and, where multi-entity domain rules exist, a `service/` (a `@Component` domain service). This layer must never depend on `infrastructure/` — dependencies point inward, and `infrastructure/*Adapter` classes implement these `port` interfaces, not the other way around.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [badge/](badge/AGENTS.md) | `Badge`/`UserBadge` entities + ports (no domain service — award logic lives in `application.badge.BadgeFacade`) |
| [board/](board/AGENTS.md) | `Board`/`Comment`/`BoardLike`/`Question`/`Answer` entities + ports (no domain service) |
| [job/](job/AGENTS.md) | `Job` entity + port |
| [user/](user/AGENTS.md) | `User`/`UserStats`/`Role`/`Tier` entities, `UserPort`/`UserStatsPort`/`EmailVerificationPort`, and `UserDomainService` (duplicate/uniqueness checks, self-identity checks) |
| [wargame/](wargame/AGENTS.md) | `Wargame` and related entities (flags, solves, bookmarks, likes, reviews, categories), the widest set of ports (including `KubernetesPodPort`), and `WargameDomainService` (flag correctness check) |

## For AI Agents

### Working In This Directory
- Entities: JPA `@Entity` classes using Lombok (`@Getter`, `@Builder`, `@NoArgsConstructor`/`@AllArgsConstructor`). Keep state mutation as named methods on the entity (`increaseLikeCount()`, `update(title, content)`, etc.) instead of adding public setters — this is an explicit convention from `../../../../../../PR/PR_DOMAIN_SERVICE_REFACTOR.md`.
- Ports: plain Java interfaces with method signatures the domain needs (`findById`, `save`, `delete`, plus domain-specific queries). A couple of ports (`wargame.WargamePort`, `wargame.SolvedWargamePort`) return `org.springframework.data.domain.Page`/`Pageable` — these come from `spring-data-commons`, not `spring-data-jpa`, so they're treated as an acceptable framework dependency rather than a JPA leak (see `REFACTORING_REPORT.md` §8.2 for the nuance if changing this).
- Domain services: only created when a rule needs no transaction/orchestration but doesn't fit cleanly on a single entity (equality/uniqueness checks, cross-entity comparisons). If a new rule only touches one entity's own fields, add a method to that entity instead of creating a domain service.

### Testing Requirements
No unit tests currently exist for entities or domain services, despite domain services (pure logic, Port-mockable) being the easiest layer in the codebase to unit test.

### Common Patterns
`@Entity @Table(name = "...")` + Lombok; `@IdClass` for composite keys (`Bookmark`/`BookmarkId`, `SolvedWargame`/`SolvedWargameId`); ports named `<Entity>Port`; domain services named `<Domain>DomainService`.

## Dependencies

### Internal
None outward (this is the innermost layer). Implemented by `../infrastructure/persistence/*` and `../infrastructure/kubernetes/*`; consumed by `../application/*`.

### External
Jakarta Persistence (`jakarta.persistence.*`) annotations only — no Spring Data JPA repository types.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
