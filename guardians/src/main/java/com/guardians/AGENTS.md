<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# guardians

## Purpose
Root application package (`com.guardians`). Contains the Spring Boot entry point plus every layer of the hexagonal/DDD architecture: controllers, application facades, domain (entities + ports + domain services), DTOs, infrastructure adapters, cross-cutting config/exception/aop/util code, and a small residual `service/` package for infra-utility services.

## Key Files
| File | Description |
|------|--------------|
| GuardiansApplication.java | `@SpringBootApplication` entry point. Also enables `@EnableRedisHttpSession` (Redis-backed HTTP sessions) and `@EnableJpaAuditing` (powers `@CreatedDate`/`@LastModifiedDate` on `User`) |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [controller/](controller/AGENTS.md) | `@RestController` classes — thin HTTP layer, delegates to Facades |
| [application/](application/AGENTS.md) | `*Facade` classes — use-case orchestration, transaction boundaries |
| [domain/](domain/AGENTS.md) | Entities, Port interfaces, and domain services — the framework-agnostic core |
| [infrastructure/](infrastructure/AGENTS.md) | Adapters implementing domain Ports (JPA, Kubernetes, S3, mail) |
| [dto/](dto/AGENTS.md) | Request/response DTOs, grouped by feature |
| [config/](config/AGENTS.md) | Spring `@Configuration` classes |
| [exception/](exception/AGENTS.md) | `CustomException`, `ErrorCode` enum, `@RestControllerAdvice` global handler |
| [aop/](aop/AGENTS.md) | AOP aspect for controller execution-time logging |
| [service/](service/AGENTS.md) | Residual infra-utility services not covered by the Port/Adapter pattern (health checks, email verification) |
| [util/](util/AGENTS.md) | `SessionUtil` — session/auth helper shared by all controllers |

## For AI Agents

### Working In This Directory
This package follows a strict dependency direction: `controller → application → domain ← infrastructure`. When adding a new feature/domain, mirror the existing pattern for an existing domain (e.g. `job` is the simplest complete example: `domain/job/{entity,port}`, `application/job/JobFacade`, `infrastructure/persistence/job/{JobAdapter,JpaJobRepository}`, `controller/JobController`, `dto/job/{req,res}`). Never let `domain/*` import JPA (`org.springframework.data.jpa.*`) or any other infra-specific type directly — those belong behind a `port` interface implemented in `infrastructure/`. See `../../../../../REFACTORING_REPORT.md` for the full rationale and known open items.

### Testing Requirements
See `../../../../test/java/com/guardians/AGENTS.md`. Test coverage is currently thin relative to the number of Facades/Adapters.

### Common Patterns
- Controllers: `@RestController` + `@RequiredArgsConstructor`, one `*Facade` dependency, `SessionUtil` for auth, responses wrapped in `dto/common/ResWrapper`.
- Facades: `@Service` + `@RequiredArgsConstructor` + class-level `@Transactional(readOnly = true)`, individual write methods annotated `@Transactional`.
- Entities: Lombok `@Entity`/`@Builder`/`@Getter`, state-changing behavior as instance methods rather than setters.
- Errors: throw `exception.CustomException` with an `exception.ErrorCode` value; `exception.GlobalExceptionHandler` converts these (and validation exceptions) into `dto.common.ErrorResult` JSON responses.

## Dependencies

### Internal
N/A — this is the application root package.

### External
Spring Boot, Spring Data JPA, Spring Data Redis/Session, Spring Security (crypto + CSRF, not full auth — session-based auth is hand-rolled via `util.SessionUtil`), fabric8 Kubernetes client, AWS S3 SDK, Lombok, MapStruct, springdoc-openapi.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
