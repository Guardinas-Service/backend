<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# user

## Purpose
User account and stats domain — the most heavily-referenced domain package, since nearly every other domain relates back to `User`. Includes a domain service for cross-cutting user validation rules.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [entity/](entity/AGENTS.md) | `User`, `UserStats`, `Role`, `Tier` |
| [port/](port/AGENTS.md) | `UserPort`, `UserStatsPort`, `EmailVerificationPort` |
| [service/](service/AGENTS.md) | `UserDomainService` — duplicate-check and same-user validation |

## For AI Agents

### Working In This Directory
`EmailVerificationPort` lives here (not under a dedicated `auth` domain package) since email verification is conceptually a user-account concern — implemented by `infrastructure.mail.EmailVerificationAdapter`. The near-duplicate `service.auth.EmailVerificationService` (dead/duplicate code predating this refactor, never implemented this port) was removed 2026-07-30, along with the rest of the residual `com.guardians.service.*` package.

### Testing Requirements
No domain-level tests currently exist, despite `UserDomainService` being pure, easily-mockable logic.

### Common Patterns
See `entity/AGENTS.md`, `port/AGENTS.md`, `service/AGENTS.md`.

## Dependencies

### Internal
Referenced by nearly every other domain (`badge`, `board`, `wargame`) via `@ManyToOne`/`@OneToMany` relations on `User`.

### External
Jakarta Persistence, Spring Data (`@CreatedDate`/`@LastModifiedDate`/`AuditingEntityListener`, from `spring-data-commons`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
