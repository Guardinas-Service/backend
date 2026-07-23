<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# req

## Purpose
Request DTOs for wargame creation, flag submission, and reviews.

## Key Files
| File | Description |
|------|-------------|
| `ReqCreateWargameDto.java` | `{ title, description, difficulty, score, categoryId, dockerImageUrl, fileUrl, flag }` — admin-only wargame creation; `difficulty` is an enum (EASY/MEDIUM/HARD), `categoryId` an FK, `flag` the answer to be stored (hashed/compared) in `WargameFlag`. |
| `ReqSubmitFlagDto.java` | `{ flag }` — a user's flag-submission attempt. |
| `ReqCreateReviewDto.java` | `{ content }` — create a wargame review. |
| `ReqUpdateReviewDto.java` | `{ content }` — update a wargame review. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
`ReqCreateWargameDto.flag` and any correct-answer data must never be echoed back through a response DTO — flag comparison happens server-side against `WargameFlag`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter` Lombok request DTOs.

## Dependencies

### Internal
Consumed by `../../../controller/` wargame endpoints, mapped to `../../../domain/wargame/entity/*` in `../../../application/`.

### External
Lombok, Jakarta Validation.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
