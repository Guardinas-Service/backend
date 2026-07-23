<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# wrapper

## Purpose
Standard Gradle Wrapper distribution files.

## Key Files
| File | Description |
|------|--------------|
| gradle-wrapper.properties | Pins Gradle to 8.13 (`distributionUrl=...gradle-8.13-bin.zip`), downloaded into `GRADLE_USER_HOME` |
| gradle-wrapper.jar | Compiled wrapper bootstrap jar (binary, not human-editable) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Never hand-edit `gradle-wrapper.jar`. To bump the Gradle version, run `./gradlew wrapper --gradle-version <version>` from the `guardians/` project root rather than editing `gradle-wrapper.properties` directly.

### Testing Requirements
N/A.

### Common Patterns
N/A.

## Dependencies

### Internal
None.

### External
Gradle 8.13 distribution, downloaded from `services.gradle.org`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
