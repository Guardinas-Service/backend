<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# mail

## Purpose
Email-verification adapter — sends a one-time verification code by HTML email and validates codes entered by the user, backed by Redis for short-lived code storage.

## Key Files
| File | Description |
|------|-------------|
| `EmailVerificationAdapter.java` | Implements `domain/user/port/EmailVerificationPort`. `sendVerificationCode(email, templatePath)` (annotated `@Async`) generates a random 6-digit code, loads an HTML template from the classpath (`%CODE%` placeholder substitution), sends it via `JavaMailSender`, and stores the code in `RedisTemplate` with a 5-minute TTL. `verifyCode(email, code)` compares against the stored Redis value. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `sendVerificationCode` is `@Async` — callers should not expect the email to have been sent by the time the method returns; only that the call was dispatched.
- The 5-minute code TTL is hardcoded in `TimeUnit.MINUTES` — if changing it, keep the Redis TTL and any related "code expired" UX in sync.
- Email send failures are currently just logged to `System.err` (not re-thrown) — a failed send won't surface as an exception to the caller.
- Template loading uses `getClass().getClassLoader().getResourceAsStream(path)`, so `templatePath` must be a classpath-relative resource path.

### Testing Requirements
No dedicated tests; would need a fake `JavaMailSender`/`RedisTemplate` (e.g. embedded Redis or Testcontainers) to test meaningfully.

### Common Patterns
`@Service @RequiredArgsConstructor class EmailVerificationAdapter implements EmailVerificationPort`.

## Dependencies

### Internal
Implements `../../domain/user/port/EmailVerificationPort`. Used by `../../application/` during user signup/password-reset flows.

### External
Spring Mail (`JavaMailSender`, `MimeMessageHelper`), Spring Data Redis (`RedisTemplate`), Jakarta Mail.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
