<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# user

## Purpose
Request and response DTOs for user signup, login, profile update, password change, and role management.

## Key Files
None directly in this directory (all content is in `req/` and `res/`).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [req/](req/AGENTS.md) | Signup, login, update-profile, change-password, update-role request DTOs |
| [res/](res/AGENTS.md) | Signup and login response DTOs |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` / `Res<Action><Entity>Dto` naming convention under `req/`/`res/`. Password fields must never appear in `res/` DTOs.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`/`@Setter`; `ResLoginDto` carries a Swagger `@Schema` per field and a `fromEntity(User)` factory.

## Dependencies

### Internal
Maps from `../../domain/user/entity/User`. Used in `../../controller/` auth/user endpoints and `../../config/security/` (login response shape).

### External
Lombok, Jakarta Validation, Jackson `@JsonFormat`, Swagger `@Schema`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
