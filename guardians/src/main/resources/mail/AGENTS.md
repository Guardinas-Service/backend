<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# mail

## Purpose
HTML email templates sent via `JavaMailSender`. Templates use a `%CODE%` placeholder that gets string-replaced with a generated 6-digit verification code before sending.

## Key Files
| File | Description |
|------|--------------|
| password-reset.html | HTML template for the password-reset verification email |
| signup-verification.html | HTML template for the signup email-verification code (the default template used by `EmailVerificationService.sendVerificationCode(email)`) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep the literal `%CODE%` placeholder token in any new/edited template — it is matched by simple `String.replace("%CODE%", code)` in both `infrastructure/mail/EmailVerificationAdapter` and `service/auth/EmailVerificationService` (duplicate implementations, see note in `service/auth/AGENTS.md`), not a templating engine. Templates are loaded via classpath resource lookup (`mail/<filename>.html`), so the path passed to `sendVerificationCode(email, templatePath)` must match the file's location under `resources/`.

### Testing Requirements
No automated tests cover email rendering; verify manually via the local MailHog-style SMTP config in `application-local.yml` (`localhost:1025`).

### Common Patterns
Plain HTML with inline styling (no templating engine like Thymeleaf/FreeMarker).

## Dependencies

### Internal
Loaded by `infrastructure/mail/EmailVerificationAdapter.java` and `service/auth/EmailVerificationService.java`.

### External
None (rendered HTML sent via SMTP).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
