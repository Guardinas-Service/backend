<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# port

## Purpose
Outbound port interfaces for the user domain, implemented by `infrastructure.persistence.user` adapters (`UserPort`, `UserStatsPort`) and `infrastructure.mail.EmailVerificationAdapter` (`EmailVerificationPort`).

## Key Files
| File | Description |
|------|--------------|
| `UserPort.java` | Lookup/persistence operations for `User` (includes duplicate-check queries used by `domain.user.service.UserDomainService`). |
| `UserStatsPort.java` | Lookup/persistence operations for `UserStats`. |
| `EmailVerificationPort.java` | Email verification code send/verify contract — lives here rather than under a dedicated `auth` domain since it's a user-account concern; implemented by Redis + SMTP in `infrastructure.mail`. |

## For AI Agents

### Working In This Directory
The near-duplicate `service.auth.EmailVerificationService` (dead/duplicate code predating this refactor, never implemented this port) was removed 2026-07-30, along with the rest of the residual `com.guardians.service.*` package.

### Testing Requirements
No port-level tests; ports are interfaces with no behavior to unit test directly.

### Common Patterns
Interface-per-aggregate, implemented 1:1 by a `*Adapter`/`*Service` in `infrastructure/`.

## Dependencies

### Internal
References `../entity` types (`User`, `UserStats`).

### External
None (plain Java interfaces).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
