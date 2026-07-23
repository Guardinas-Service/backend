<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# resources

## Purpose
Test-only Spring configuration profile, isolating tests from real infrastructure.

## Key Files
| File | Description |
|------|--------------|
| application-test.yml | H2 in-memory DB (`jdbc:h2:mem:testdb`, `ddl-auto: create-drop`), session `store-type: none` (no Redis needed), dummy AWS credentials, `localhost:25` mail host (no real SMTP send expected) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
Ensure any new test that needs Spring context uses a profile that resolves to this config (e.g. `@ActiveProfiles("test")`) rather than hitting the real `application.yml`/Vault-backed config.

### Testing Requirements
This file *is* the test config — no further setup needed for context-loading tests as long as the `test` profile is active.

### Common Patterns
N/A.

## Dependencies

### Internal
None.

### External
H2 in-memory database (note: `h2` is not explicitly listed as a dependency in `../../../build.gradle` — confirm it's pulled in transitively via `spring-boot-starter-test` or add it explicitly if H2-backed tests fail to start).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
