<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for creating and updating answers.

## Key Files
| File | Description |
|------|--------------|
| `ReqCreateAnswerDto.java` | `@Getter @Setter` — body for creating an answer to a question. |
| `ReqUpdateAnswerDto.java` | `@Getter @Setter` — body for updating an existing answer. |

## For AI Agents

### Working In This Directory
Follow the `Req<Action><Entity>Dto` naming convention. Add Jakarta Validation annotations per field as needed (`@NotBlank`, etc.); verify current annotations in-file before assuming coverage.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` (mutable, so Jackson can bind incoming JSON) — no `@Builder`, consistent with other `req/` DTOs.

## Dependencies

### Internal
Consumed by `application.board.*Facade` / answer controller (`answer` feature is under `board`'s Q&A umbrella).

### External
Lombok, Jakarta Validation, Jackson.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
