<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# service

## Purpose
Residual package from the pre-DDD architecture. After the Facade/Port/Adapter refactor (see `../../../../../REFACTORING_REPORT.md`), all domain business logic moved to `application/` (Facades) and `infrastructure/` (Adapters); only infrastructure-utility services with no domain logic remain here.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [admin/](admin/AGENTS.md) | `HealthCheckService` — polls external ops tooling (ArgoCD, Harbor, Grafana, Jenkins) for status |
| [auth/](auth/AGENTS.md) | `EmailVerificationService` — Redis + SMTP email verification code sender (near-duplicate of `infrastructure/mail/EmailVerificationAdapter`) |

## For AI Agents

### Working In This Directory
Do not add new domain logic here — new business logic belongs in `../application/<domain>/` (Facade) with data access behind a `../domain/<domain>/port/` interface implemented in `../infrastructure/`. This package is intentionally being kept minimal.

### Testing Requirements
See subdirectory AGENTS.md files.

### Common Patterns
Plain `@Service` classes injected directly by controllers/Facades — no Port/Adapter indirection (deliberate, since these wrap external HTTP/SMTP calls rather than domain data).

## Dependencies

### Internal
`admin.HealthCheckService` used by `../controller/HealthCheckController`. `auth.EmailVerificationService` appears to duplicate `../infrastructure/mail/EmailVerificationAdapter` (which implements `domain.user.port.EmailVerificationPort` and is what `application.auth.AuthFacade` actually calls) — verify which one is still wired into a controller before modifying either.

### External
Spring `RestTemplate`, Jackson `ObjectMapper`, Spring Mail, Spring Data Redis.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
