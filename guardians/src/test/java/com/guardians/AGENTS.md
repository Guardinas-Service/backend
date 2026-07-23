<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# guardians

## Purpose
Root test package mirroring `com.guardians` from the main source set.

## Key Files
| File | Description |
|------|--------------|
| GuardiansApplicationTests.java | `@SpringBootTest` smoke test — just asserts the Spring context loads (`contextLoads()`) |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [controller/](controller/AGENTS.md) | Standalone-`MockMvc` unit tests for a subset of controllers |

## For AI Agents

### Working In This Directory
`GuardiansApplicationTests` requires a full Spring context to load — if it starts failing, check for missing/misconfigured beans (Vault connectivity, `@ConfigurationProperties` binding, etc.) rather than assuming a business-logic bug. It runs against whatever profile is active in the test run (see `../../../resources/AGENTS.md`).

### Testing Requirements
Run via `./gradlew test`.

### Common Patterns
`@SpringBootTest` for context-load verification vs. Mockito-based standalone `MockMvc` for controller-level tests (see `controller/AGENTS.md`).

## Dependencies

### Internal
Exercises the full `com.guardians` application context.

### External
`spring-boot-starter-test`, JUnit 5.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
