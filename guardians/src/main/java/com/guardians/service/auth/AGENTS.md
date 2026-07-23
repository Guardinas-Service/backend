<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# auth

## Purpose
Redis + SMTP email verification code service, used for signup/password-reset flows.

## Key Files
| File | Description |
|------|--------------|
| EmailVerificationService.java | `@Service`; `sendVerificationCode(email, templatePath)` (async, `@Async`) generates a random 6-digit code, renders the HTML template from `resources/mail/`, sends via `JavaMailSender`, and stores the code in Redis (`RedisTemplate<String,String>`) with a 5-minute TTL keyed by email. `verifyCode(email, code)` compares against the stored Redis value. Overload `sendVerificationCode(email)` defaults to `mail/signup-verification.html` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
This class is logic-for-logic identical to `../../infrastructure/mail/EmailVerificationAdapter.java` (which implements `domain.user.port.EmailVerificationPort` and is what `application.auth.AuthFacade`/`application.user.UserFacade` actually depend on via the port interface). Before changing verification behavior, check which of the two is actually referenced by an `@Autowired`/constructor-injected field somewhere — if this class in `service/auth` has no remaining callers, it's dead code left over from the pre-Port/Adapter refactor and a candidate for deletion rather than a second place to fix bugs.

### Testing Requirements
No dedicated tests; would need to mock `JavaMailSender` and `RedisTemplate`.

### Common Patterns
`@Async` for non-blocking email send; Redis TTL used as a lightweight verification-code expiry mechanism instead of a DB table.

## Dependencies

### Internal
Reads templates from `../../../../resources/mail/`.

### External
Spring Mail (`JavaMailSender`), Spring Data Redis (`RedisTemplate`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
