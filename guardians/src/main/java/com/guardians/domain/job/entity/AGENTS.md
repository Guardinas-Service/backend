<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# entity

## Purpose
JPA entity for the job-board domain.

## Key Files
| File | Description |
|------|--------------|
| `Job.java` | `@Entity` — a job posting (title, company, description, etc.). |

## For AI Agents

### Working In This Directory
Single-entity package; the smallest domain in the codebase.

### Testing Requirements
No entity-level tests currently exist.

### Common Patterns
Lombok `@Getter`/`@NoArgsConstructor`/`@Builder` JPA entity, consistent with the rest of `domain/*/entity`.

## Dependencies

### Internal
None — `Job` is a standalone entity with no relations to other domains.

### External
Jakarta Persistence, Lombok.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
