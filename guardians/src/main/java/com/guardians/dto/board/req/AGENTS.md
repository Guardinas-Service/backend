<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for creating/updating board posts and comments.

## Key Files
| File | Description |
|------|-------------|
| `ReqCreateBoardDto.java` | `{ title, content }` — create a board post. |
| `ReqUpdateBoardDto.java` | `{ title, content }` — update a board post. |
| `ReqCreateCommentDto.java` | `{ content }` — create a comment on a board post. |
| `ReqUpdateCommentDto.java` | `{ content }` — update a comment. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Bound from JSON request bodies via `@RequestBody @Valid` in controllers — check for Jakarta Validation annotations (e.g. `@NotBlank`) per-field before assuming a field is optional.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` (setters needed for Jackson binding) plain Lombok request DTOs.

## Dependencies

### Internal
Consumed by `../../../controller/` board/comment endpoints, mapped to `../../../domain/board/entity/*` in `../../../application/`.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
