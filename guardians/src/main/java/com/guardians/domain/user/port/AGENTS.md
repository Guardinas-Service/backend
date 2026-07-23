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
Note the near-duplicate `service.auth.EmailVerificationService` (see `../../../service/auth/AGENTS.md`) — that class does NOT implement `EmailVerificationPort` and is believed to be dead/duplicate code predating this refactor.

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
