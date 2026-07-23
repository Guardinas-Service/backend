<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# exception

## Purpose
Centralized error handling: a single custom runtime exception type carrying a typed error code, an enum defining every business error code/message/HTTP status, and a global `@RestControllerAdvice` that converts exceptions into a consistent JSON error shape.

## Key Files
| File | Description |
|------|--------------|
| CustomException.java | `RuntimeException` subclass carrying an `ErrorCode` (`@Getter`); optional message override constructor |
| ErrorCode.java | `@Getter @AllArgsConstructor` enum — every business error (`(int code, String message, HttpStatus httpStatus)`), grouped by numeric range: user/login `1000s`, signup `1100s`, board `1200s`, wargame `1400s`, misc `9000s` |
| GlobalExceptionHandler.java | `@RestControllerAdvice`; handles `MethodArgumentNotValidException`, `MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException` (all mapped to `ErrorCode.NOT_VALID_ARGUMENT`), and `CustomException` (uses the exception's own `ErrorCode`) — all return `dto.common.ErrorResult` |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- Adding a new business error: add an `ErrorCode` constant in the appropriate numeric range, then `throw new CustomException(ErrorCode.YOUR_CODE)` from a Facade/DomainService — do not throw raw `RuntimeException`/`IllegalArgumentException` for expected business failures (a few Facades, e.g. `BadgeFacade`, still throw `IllegalArgumentException` in some `orElseThrow`s — inconsistent with the rest of the codebase; prefer `CustomException` for new code).
- `GlobalExceptionHandler` is the only place HTTP status codes for errors are decided — controllers should never set error status codes manually.

### Testing Requirements
No dedicated unit tests currently; validated indirectly through controller tests hitting invalid input.

### Common Patterns
Enum-driven error codes with embedded `HttpStatus`; `@RestControllerAdvice` for centralized translation to `ResponseEntity<ErrorResult>`.

## Dependencies

### Internal
`dto.common.ErrorResult` for the response body shape. Used throughout `application/`, `domain/*/service`, and `controller/`.

### External
Spring Web (`@RestControllerAdvice`, `MethodArgumentNotValidException`, etc.), Spring `HttpStatus`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
