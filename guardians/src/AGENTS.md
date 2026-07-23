<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# src

## Purpose
Standard Gradle/Maven-style source root, split into `main` (application code and resources) and `test` (JUnit tests). Also contains two stray design artifacts at this level (not part of the build).

## Key Files
| File | Description |
|------|--------------|
| PackageDiagram2.png | Package/architecture diagram image (design reference, not used by the build) |
| test.puml | PlantUML source file, likely the source for a diagram (design reference, not used by the build) |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [main/](main/AGENTS.md) | Application source code and resources |
| [test/](test/AGENTS.md) | JUnit test source and test resources |

## For AI Agents

### Working In This Directory
`PackageDiagram2.png` and `test.puml` are design/documentation artifacts left at the `src/` root rather than under `main` or `test` — they are not compiled or packaged. Leave them here unless asked to relocate/clean up.

### Testing Requirements
See `test/AGENTS.md`.

### Common Patterns
N/A at this level.

## Dependencies

### Internal
None.

### External
None.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
