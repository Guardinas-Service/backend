<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# mail

## Purpose
HTML email templates sent via `JavaMailSender`. Templates use a `%CODE%` placeholder that gets string-replaced with a generated 6-digit verification code before sending.

## Key Files
| File | Description |
|------|--------------|
| password-reset.html | HTML template for the password-reset verification email |
| signup-verification.html | HTML template for the signup email-verification code (the default template used by `AuthFacade.sendVerificationCode(email)`) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Keep the literal `%CODE%` placeholder token in any new/edited template — it is matched by simple `String.replace("%CODE%", code)` in `infrastructure/mail/EmailVerificationAdapter`, not a templating engine. Templates are loaded via classpath resource lookup (`mail/<filename>.html`), so the path passed to `sendVerificationCode(email, templatePath)` must match the file's location under `resources/`. (The duplicate `service/auth/EmailVerificationService` that used to also load these templates was dead code and was removed 2026-07-30.)

### Testing Requirements
No automated tests cover email rendering; verify manually via the local MailHog-style SMTP config in `application-local.yml` (`localhost:1025`).

### Common Patterns
Plain HTML with inline styling (no templating engine like Thymeleaf/FreeMarker).

## Dependencies

### Internal
Loaded by `infrastructure/mail/EmailVerificationAdapter.java`.

### External
None (rendered HTML sent via SMTP).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
