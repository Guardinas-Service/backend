<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# service

## Purpose
Domain service for user-related cross-cutting validation rules that don't belong to a single use case (`application`) or the `User` entity itself.

## Key Files
| File | Description |
|------|--------------|
| `UserDomainService.java` | `@Component` — `validateDuplicate(email, username)` (throws `CustomException(DUPLICATE_EMAIL/DUPLICATE_USERNAME)`), `validateSameUser(sessionUserId, targetUserId)` (throws `CustomException(PERMISSION_DENIED)`). Depends only on `UserPort`. |

## For AI Agents

### Working In This Directory
Keep this class pure/stateless (no persistence writes) — it exists specifically to hold reusable validation logic that `application.user.*Facade` classes call before mutating state.

### Testing Requirements
No tests currently exist despite this being simple, easily-mockable logic (`UserPort` is its only dependency) — a good first unit-test candidate if adding coverage here.

### Common Patterns
`@Component @RequiredArgsConstructor`, throws `com.guardians.exception.CustomException` with a `com.guardians.exception.ErrorCode` on validation failure (same error-handling convention as the rest of the codebase).

## Dependencies

### Internal
`domain.user.port.UserPort`, `com.guardians.exception.CustomException`/`ErrorCode`.

### External
Lombok (`@RequiredArgsConstructor`), Spring (`@Component`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
