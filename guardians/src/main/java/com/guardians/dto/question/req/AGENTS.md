<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for creating/updating Q&A questions.

## Key Files
| File | Description |
|------|-------------|
| `ReqCreateQuestionDto.java` | Create a question (title/content, likely scoped to a wargame). |
| `ReqUpdateQuestionDto.java` | Update a question. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Bound from JSON request bodies via `@RequestBody @Valid` in controllers.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` Lombok request DTOs.

## Dependencies

### Internal
Consumed by `../../../controller/` Q&A endpoints, mapped to `../../../domain/board/entity/Question` in `../../../application/`.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
