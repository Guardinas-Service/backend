<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# guardians

## Purpose
The Spring Boot 3 / Java 17 Gradle project root for the BeeGuardians backend REST API (`group = com.guardians`, `rootProject.name = 'guardians'`). Provides wargame (CTF challenge) management with per-user Kubernetes pod instances, a Q&A/community board, badges, job postings, and ranking/dashboard features. Persists to PostgreSQL via Spring Data JPA and uses Redis for HTTP session storage (`spring-session-data-redis`) and email-verification-code caching.

## Key Files
| File | Description |
|------|--------------|
| build.gradle | Gradle build config: Spring Boot 3.2.5, Java 17 toolchain, dependencies for web, webflux, security, JPA, Redis session, validation, Lombok, MapStruct, Swagger/springdoc, AWS S3 SDK, fabric8 Kubernetes client, Spring Cloud Vault, Actuator+Micrometer/Prometheus, AOP |
| settings.gradle | Declares `rootProject.name = 'guardians'` |
| Dockerfile | Two-stage build: `gradle:8.5-jdk17` build stage runs `./gradlew build -x test`, then an `openjdk:17-jdk-slim` runtime stage that imports `certs/harbor-ca.crt` into the JVM trust store and runs the jar |
| docker-compose.yml | Local dev stack: `postgres:15` (db `ctfdb`, user/pass `ctf`) and `redis:7` with AOF persistence |
| gradlew / gradlew.bat | Gradle wrapper scripts |
| .dockerignore / .gitignore / .gitattributes | Standard ignore/attribute files |
| HELP.md | Boilerplate Spring Initializr reference links |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [src/](src/AGENTS.md) | Application source, tests, and resources |
| [gradle/](gradle/AGENTS.md) | Gradle wrapper files |

## For AI Agents

### Working In This Directory
- Build with `./gradlew build`; run tests with `./gradlew test` (JUnit 5 via `useJUnitPlatform()`).
- Configuration is environment-variable driven and optionally pulled from HashiCorp Vault (`spring.config.import: optional:vault://`) — see `src/main/resources/AGENTS.md` for the profile breakdown (`application.yml` prod/vault, `application-local.yml` local Docker Compose, `src/test/resources/application-test.yml` H2 in-memory).
- The architecture follows DDD + Facade + DIP: `controller` → `application` (Facade, transaction boundary) → `domain` (entity + port interface, no infra deps) ← `infrastructure` (JPA/K8s/S3/mail adapters implementing the ports). See `src/main/java/com/guardians/AGENTS.md` and `../REFACTORING_REPORT.md` for full rationale.
- Two loose ends noted in the refactor report: `service/s3/S3ServiceImpl` conceptually belongs in `infrastructure/s3/` but the current tree already has it there (`infrastructure/s3/S3ServiceImpl.java`) — `service/` now only holds `admin/HealthCheckService` and `auth/EmailVerificationService`, both infra-utility services intentionally kept outside the port/adapter pattern.

### Testing Requirements
Run `./gradlew test`. Tests use `spring-boot-starter-test`, Mockito, and `spring-security-test`; controller tests use standalone `MockMvc`. Note: `src/test/java/com/guardians/controller/WargameControllerTest.java` still mocks the pre-refactor `WargameService`/`KubernetesPodService`/`KubernetesKaliPodServiceImpl` classes, which no longer exist in `src/main/java` (replaced by `WargameFacade`) — this test file is stale and will not compile against current `main` sources without updating it to mock `WargameFacade` instead.

### Common Patterns
- Lombok (`@Getter`, `@Builder`, `@RequiredArgsConstructor`) throughout; MapStruct configured via `config/MapperConfig.java` but most DTO mapping is done by hand with static `fromEntity(...)` factory methods.
- Controllers never contain business logic — they extract session info via `util/SessionUtil`, delegate to a single `*Facade`, and wrap the result in `dto/common/ResWrapper`.
- Domain entities encapsulate state transitions as methods (e.g. `Wargame.increaseLikeCount()`, `Board.update()`) rather than exposing setters.

## Dependencies

### Internal
N/A — project root.

### External
Spring Boot 3.2.5 (web, webflux, security, validation, data-jpa, data-redis, mail, actuator, aop), PostgreSQL driver, Spring Session (Redis-backed), Spring Cloud Vault, Lombok, MapStruct, springdoc-openapi (Swagger UI), AWS S3 SDK v2, fabric8 kubernetes-client, Micrometer/Prometheus.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
