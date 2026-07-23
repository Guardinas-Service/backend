<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# user

## Purpose
Account lifecycle: signup, login, profile editing, password change/reset, profile image upload, and admin user management.

## Key Files
| File | Description |
|------|--------------|
| UserFacade.java | `@Service @Slf4j @Transactional(readOnly = true)`. `createUser` (delegates duplicate-check to `UserDomainService.validateDuplicate`, hashes password via `PasswordEncoder`, sets default profile image via `S3Service.getDefaultProfileUrl()`, uses the `User.create(...)` static factory), `login` (verifies password, updates last-login timestamp), `updateUserRole`, `isEmailExists`, `updateUserInfo`/`changePassword`/`deleteUser` (all manually check `sessionUserId.equals(targetUserId)` inline — see note below), `verifyResetPassword` (checks a code via `EmailVerificationPort` then updates password), `getAllUsers`, `adminDeleteUser`, `getUserInfo`, `getEmailByUserId`, `findUserIdByEmail`, profile image methods (`updateProfileImageUrl`, `uploadProfileImage` — delegates actual upload to `S3Service`, `resetProfileImage`) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `updateUserInfo`, `changePassword`, and `deleteUser` each re-implement the `sessionUserId.equals(targetUserId)` self-identity check inline rather than calling `domain.user.service.UserDomainService.validateSameUser(...)`, even though that exact method exists and is unused here — this is a leftover duplication flagged in `REFACTORING_REPORT.md` §2.1. When touching any of these three methods, consider replacing the inline check with `userDomainService.validateSameUser(sessionUserId, targetUserId)` for consistency (note: the error codes differ slightly today — `updateUserInfo` throws `PERMISSION_DENIED`, `changePassword`/`deleteUser` throw `UNAUTHORIZED_ACCESS` — confirm the intended code before consolidating).
- `adminDeleteUser` is correctly marked `@Transactional` (this was a bug fixed during the refactor per `REFACTORING_REPORT.md` §8.3 — the pre-refactor `UserServiceImpl.adminDeleteUser` was missing it).
- Profile image default/reset logic depends on `AwsS3Properties.defaultProfileUrl` (`DEFAULT_PROFILE_URL` env var) — see `config/AGENTS.md`.

### Testing Requirements
No dedicated unit tests for this Facade; `UserControllerTest` exists at the controller level.

### Common Patterns
`getUserWithStats(userId)` is a private helper used by most methods to load a `User` with its `UserStats` eagerly (`UserPort.findWithStatsById`) and throw `USER_NOT_FOUND` if missing — reuse it rather than calling `userPort.findById` directly when stats are needed.

## Dependencies

### Internal
`domain.user.port.{UserPort,EmailVerificationPort}`, `domain.user.service.UserDomainService`, `infrastructure.s3.S3Service`, `dto.user.res.{ResCreateUserDto,ResLoginDto}`.

### External
Spring Security `PasswordEncoder` (BCrypt, from `config/PasswordEncoderConfig`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
