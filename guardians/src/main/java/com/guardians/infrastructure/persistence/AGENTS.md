<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# persistence

## Purpose
JPA persistence adapters, one subpackage per domain. Each subpackage pairs a public `*Adapter` (implements the domain `Port` interface, `@Repository`) with a package-private `Jpa*Repository` (`extends JpaRepository<Entity, Id>`) that it delegates to.

## Key Files
None directly in this directory (all content is in the domain subpackages).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [badge/](badge/AGENTS.md) | Badge and user-badge JPA adapters |
| [board/](board/AGENTS.md) | Board, comment, question, answer, board-like JPA adapters |
| [job/](job/AGENTS.md) | Job posting JPA adapter |
| [user/](user/AGENTS.md) | User and user-stats JPA adapters |
| [wargame/](wargame/AGENTS.md) | Wargame, category, flag, review, bookmark, solved-wargame, wargame-like JPA adapters |

## For AI Agents

### Working In This Directory
When adding a new domain, create the `Jpa<Entity>Repository` (package-private `interface ... extends JpaRepository<Entity, Id>`) alongside its `<Entity>Adapter` (public, `@Repository`, implements the domain `Port`, injects the `Jpa*Repository` and delegates each method 1:1). See `../AGENTS.md` for the fuller convention.

### Testing Requirements
No dedicated tests for adapters currently; `@DataJpaTest` slice tests would be reasonable candidates.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`.

## Dependencies

### Internal
Implements interfaces from `../../domain/*/port`. Injected into `../../application/*Facade` classes via the Port interface.

### External
Spring Data JPA, PostgreSQL driver.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
