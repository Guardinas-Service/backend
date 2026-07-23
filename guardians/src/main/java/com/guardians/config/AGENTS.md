<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# config

## Purpose
All Spring `@Configuration` classes: security/CSRF, CORS, JPA/auditing, async execution, Redis sessions, S3 client + typed properties, MapStruct defaults, and Swagger/OpenAPI setup.

## Key Files
| File | Description |
|------|--------------|
| SecurityConfig.java | `SecurityFilterChain` bean. CORS enabled (delegates to `CorsConfig`); CSRF enabled with `CookieCsrfTokenRepository.withHttpOnlyFalse()` (so frontend JS can read the `XSRF-TOKEN` cookie and echo it as `X-XSRF-TOKEN`), ignoring `/api/users/login`, `/api/users/logout`, `/api/users`; session policy `IF_REQUIRED`; **all requests `permitAll()`** — Spring Security itself does not enforce authorization, that's delegated to `util.SessionUtil` inside controllers; HTTP Basic and form login disabled |
| CorsConfig.java | `CorsConfigurationSource` bean — allowed origins/methods/headers for the SPA frontend |
| JpaConfig.java | Exposes the `EntityManager` as a bean (`@PersistenceContext`) |
| AsyncConfig.java | `@EnableAsync` — backs `@Async` methods like `EmailVerificationAdapter.sendVerificationCode` |
| RedisConfig.java | `@EnableRedisHttpSession` — Redis-backed `HttpSession` storage |
| AppConfig.java | Generic bean config; defines the `RestTemplate` bean used by `service.admin.HealthCheckService` |
| PasswordEncoderConfig.java | `PasswordEncoder` bean (`BCryptPasswordEncoder`) |
| S3Config.java | `S3Client` bean built from `AwsS3Properties` (static credentials, region) |
| AwsS3Properties.java | `@ConfigurationProperties(prefix = "aws.s3")` — binds `aws.s3.*` YAML keys (access-key, secret-key, region, bucket, default-profile-url) |
| MapperConfig.java | Shared MapStruct `@MapperConfig` (component model, null-value handling, unmapped-target reporting policy) — most DTO mapping in this codebase is still done by hand via static `fromEntity()` methods rather than generated MapStruct mappers |
| SwaggerConfig.java | `GroupedOpenApi`/`Info` beans for springdoc — powers the `/swagger-ui.html` UI |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `SecurityConfig` is unusual: it enables CSRF but disables all authorization (`permitAll()` everywhere) and relies entirely on `util.SessionUtil` in each controller for actual auth checks. Don't assume adding a `.hasRole(...)` rule here will do anything meaningful — auth changes belong in `SessionUtil` calls within controllers instead.
- Frontend integration requires the CSRF cookie flow described in `../../../../../../PR/PR_N1_SECURITY.md` (fetch `XSRF-TOKEN` cookie, send back as `X-XSRF-TOKEN` header on mutating requests).

### Testing Requirements
No dedicated tests for config classes; validated indirectly via integration/controller tests and manual verification (Swagger UI, CORS preflight, session persistence in Redis).

### Common Patterns
Standard `@Configuration` + `@Bean` methods; `@ConfigurationProperties` for typed external config binding (`AwsS3Properties`).

## Dependencies

### Internal
Consumed throughout — `SecurityConfig`/`CorsConfig` are framework-level filters; `AwsS3Properties`/`S3Config` feed `infrastructure.s3.S3ServiceImpl`; `AppConfig`'s `RestTemplate` feeds `service.admin.HealthCheckService`.

### External
Spring Security, Spring Session Data Redis, AWS S3 SDK, springdoc-openapi, MapStruct.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
