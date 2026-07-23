<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for user auth and account management.

## Key Files
| File | Description |
|------|-------------|
| `ReqCreateUserDto.java` | `{ username, email, password }` — signup. |
| `ReqLoginDto.java` | Login credentials (email/password). |
| `ReqUpdateUserDto.java` | Profile update (e.g. username, profile image). |
| `ReqChangePasswordDto.java` | Password change (current + new password). |
| `ReqUpdateUserRoleDto.java` | Admin-only role change request. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
`ReqCreateUserDto` fields carry Jakarta Validation annotations (email format, password constraints) — verify these per-field rather than assuming. `ReqUpdateUserRoleDto` should only be reachable from admin-guarded controller endpoints.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` Lombok request DTOs.

## Dependencies

### Internal
Consumed by `../../../controller/` auth/user endpoints, mapped to `../../../domain/user/entity/User` in `../../../application/`.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
