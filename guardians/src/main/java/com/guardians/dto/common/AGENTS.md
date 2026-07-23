<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# common

## Purpose
The shared API response envelope used by every controller in the application. `ResWrapper<T>` wraps either a success/list/error payload and is what every `@RestController` method returns.

## Key Files
| File | Description |
|------|-------------|
| `ResWrapper.java` | Generic envelope `{ result: T }`. Static factories `resSuccess(message, data)`, `resList(message, list, count)`, `resException(Exception)`, `resCustomException(CustomException)`, `resError(message)` build the appropriate result payload and HTTP-style status/errorCode. |
| `SuccessResult.java` | `{ status, data, message }` — payload for single-object success responses. |
| `ListResult.java` | `{ status, data, message, count }` — payload for paginated/list success responses. |
| `ErrorResult.java` | `{ status, errorCode, message }` — payload for error responses. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- Every controller response should go through `ResWrapper`'s static factories rather than constructing `SuccessResult`/`ErrorResult`/`ListResult` directly, so the envelope shape stays consistent.
- `resCustomException` reads status/code/message off `CustomException`'s `ErrorCode`; `resException` is the generic fallback (status 499, errorCode 9999) used by the global exception handler for unexpected exceptions.

### Testing Requirements
No dedicated tests; exercised indirectly via controller/exception-handler tests.

### Common Patterns
`@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor` plus a Swagger `@Schema` on `ResWrapper`.

## Dependencies

### Internal
Used by every class in `../../controller/`. `resCustomException` reads `../../exception/CustomException` and its `ErrorCode`.

### External
Lombok, Swagger `@Schema` annotations.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
