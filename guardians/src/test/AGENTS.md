<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# test

## Purpose
Root of the test source set: JUnit 5 test classes (`java/`) and test-only configuration (`resources/`, an H2 in-memory profile).

## Key Files
None directly.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [java/](java/AGENTS.md) | Test Java source, mirroring the `com.guardians` package structure |
| [resources/](resources/AGENTS.md) | `application-test.yml` — H2 in-memory DB profile for tests |

## For AI Agents

### Working In This Directory
Run via `./gradlew test` (JUnit Platform). Test coverage here is limited to a handful of controller tests plus a Spring context-load smoke test — most of the `application`/`domain`/`infrastructure` layers created by the DDD refactor (see `../../../REFACTORING_REPORT.md`) currently have no dedicated unit tests.

### Testing Requirements
See `java/AGENTS.md` for the important caveat about a stale controller test referencing pre-refactor classes.

### Common Patterns
Tests use `@ExtendWith(MockitoExtension.class)` with `@Mock`/`@InjectMocks` and standalone `MockMvc` (`MockMvcBuilders.standaloneSetup(...)`) rather than full `@SpringBootTest` web slices, except for the context-load smoke test.

## Dependencies

### Internal
Mirrors `../main/java/com/guardians` classes under test.

### External
JUnit 5, Mockito, `spring-boot-starter-test`, `spring-security-test`, H2 (test-scope in-memory DB, implied by `application-test.yml` though not listed in `build.gradle` — verify `h2` is on the test classpath if tests using that profile fail to start).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
