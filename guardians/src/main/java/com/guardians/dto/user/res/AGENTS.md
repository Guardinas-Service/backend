<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for user auth.

## Key Files
| File | Description |
|------|-------------|
| `ResCreateUserDto.java` | Echoes the created user after signup. |
| `ResLoginDto.java` | `{ id, username, email, profileImageUrl, lastLoginAt, role }` — returned on successful login; `fromEntity(User)` factory maps `role` via `user.getRole().name()`. Never includes the password. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Never add a password/credential field to any DTO in this directory — these responses are serialized directly to the client.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Builder`, `fromEntity(User)` static factory, Swagger `@Schema` per field on `ResLoginDto`.

## Dependencies

### Internal
Maps from `../../../domain/user/entity/User`. Used in `../../../controller/` auth endpoints.

### External
Lombok, Jackson `@JsonFormat`, Swagger `@Schema`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
