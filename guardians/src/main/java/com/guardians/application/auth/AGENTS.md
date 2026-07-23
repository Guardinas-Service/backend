<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# auth

## Purpose
Thin Facade wrapping email-verification for auth-related flows (signup verification, password reset).

## Key Files
| File | Description |
|------|--------------|
| AuthFacade.java | `@Service @RequiredArgsConstructor`; wraps `domain.user.port.EmailVerificationPort`. `sendVerificationCode(email, templatePath)` / `sendVerificationCode(email)` (defaults to `mail/signup-verification.html`), and `verifyCode(email, code)` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
This Facade has no `@Transactional` methods since it does no DB work — it purely proxies to `EmailVerificationPort` (implemented by `infrastructure.mail.EmailVerificationAdapter`). Called by `controller.UserController` for signup verification and by `application.user.UserFacade` (indirectly, via `EmailVerificationPort` directly, not through this Facade) for password reset — verify which callers use `AuthFacade` vs. the raw port before assuming this is the only entry point.

### Testing Requirements
No dedicated tests.

### Common Patterns
Simple delegation Facade — no orchestration logic of its own.

## Dependencies

### Internal
`domain.user.port.EmailVerificationPort`.

### External
None directly (Spring `@Service` only).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
