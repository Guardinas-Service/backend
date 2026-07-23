<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# gradle

## Purpose
Holds the Gradle Wrapper, which pins the exact Gradle version used to build this project so contributors and CI don't need Gradle installed globally.

## Key Files
None directly (see subdirectory).

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [wrapper/](wrapper/AGENTS.md) | Gradle wrapper jar and properties |

## For AI Agents

### Working In This Directory
Do not hand-edit wrapper files; regenerate via `./gradlew wrapper --gradle-version <version>` if the Gradle version needs to change.

### Testing Requirements
N/A.

### Common Patterns
N/A.

## Dependencies

### Internal
None.

### External
Gradle 8.13 (per `wrapper/gradle-wrapper.properties`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
