<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# res

## Purpose
Response DTOs for the answer feature, mapped from `domain.board.entity.Answer`.

## Key Files
| File | Description |
|------|--------------|
| `ResAnswerDetailDto.java` | `@Getter @Setter @Builder` — full answer detail view. |
| `ResAnswerListDto.java` | `@Getter @Setter @Builder` — list-item view of `Answer`. |
| `ResCreateAnswerDto.java` | `@Getter @Setter @Builder` — response after creating an `Answer`. |
| `ResUpdateAnswerDto.java` | `@Getter @Setter @Builder` — response after updating an `Answer`. |

## For AI Agents

### Working In This Directory
Follow the `Res<Action><Entity>Dto` naming convention; each should expose a static `fromEntity(Answer, ...)` factory mapping from `domain.board.entity.Answer`.

### Testing Requirements
No dedicated tests; DTOs are exercised via controller tests.

### Common Patterns
`@Getter @Setter @Builder`; static `fromEntity` factories.

## Dependencies

### Internal
`domain.board.entity.Answer`.

### External
Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
