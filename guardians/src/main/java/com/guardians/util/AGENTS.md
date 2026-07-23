<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# util

## Purpose
Small stateless utility classes shared across controllers. Currently holds the session/auth-check helper that every controller uses instead of Spring Security's authentication mechanism.

## Key Files
| File | Description |
|------|--------------|
| SessionUtil.java | Static-method-only utility class (private constructor) for extracting `userId`/`role` from `HttpSession` and enforcing auth rules: `getRequiredUserId` (throws `NOT_LOGGED_IN`), `getUserIdOrNull`/`getRoleOrNull` (nullable, for optional-auth endpoints), `requireAdmin` (throws `PERMISSION_DENIED` if role != ADMIN), `requireSameUser`/`requireSameUserOrAdmin` (throws `UNAUTHORIZED_ACCESS`) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
This is the *de facto* authorization layer for the whole app — `config/SecurityConfig` deliberately `permitAll()`s every request and disables Spring Security's own auth, delegating all real auth/authz decisions to `SessionUtil` calls inside each controller method. When adding a new protected endpoint, call the appropriate `SessionUtil.require*` method at the top of the controller method rather than adding Spring Security rules.

### Testing Requirements
No dedicated unit tests; covered indirectly by controller tests that set `MockHttpSession` attributes.

### Common Patterns
All methods are static; session attributes read are `"userId"` (`Long`) and `"role"` (`String`, parsed to the `domain.user.entity.Role` enum).

## Dependencies

### Internal
`domain.user.entity.Role`, `exception.CustomException`/`ErrorCode`. Used by every class in `../controller/`.

### External
`jakarta.servlet.http.HttpSession`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
