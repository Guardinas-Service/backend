<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# resources

## Purpose
Spring Boot configuration files and static assets packaged into the runtime jar: application config profiles, HTML email templates, and a TLS CA certificate.

## Key Files
| File | Description |
|------|--------------|
| application.yml | Default/production profile. Pulls most secrets from environment variables and optionally HashiCorp Vault (`spring.config.import: optional:vault://`, AppRole auth against `${VAULT_URI}`). Configures PostgreSQL (HikariCP pool: max 30, min-idle 5), JPA (`ddl-auto: update`, `open-in-view: false`), Redis-backed sessions (30 min timeout, `same-site: none`), SMTP mail, AWS S3, Swagger UI path, and Prometheus actuator exposure |
| application-local.yml | Local override profile for `docker-compose.yml` (localhost Postgres/Redis, MailHog-style SMTP on `localhost:1025`, dummy S3 credentials, non-secure session cookie) |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [certs/](certs/AGENTS.md) | Harbor registry CA certificate, baked into the Docker image's trust store |
| [mail/](mail/AGENTS.md) | HTML email templates for verification/password-reset flows |

## For AI Agents

### Working In This Directory
- Never commit real secrets into `application.yml`/`application-local.yml` — production values come from env vars or Vault; `application-local.yml` intentionally uses dummy/placeholder credentials for local dev.
- Activate the local profile with `SPRING_PROFILES_ACTIVE=local` when running against `docker-compose.yml`.
- The Vault integration is `fail-fast: false`, so the app can still boot without Vault reachable (falls back to plain env vars / defaults).

### Testing Requirements
Tests use a separate profile (`src/test/resources/application-test.yml`, H2 in-memory), not these files.

### Common Patterns
YAML config keyed by Spring relaxed binding (`aws.s3.*` bound to `config/AwsS3Properties.java` via `@ConfigurationProperties(prefix = "aws.s3")`).

## Dependencies

### Internal
Consumed by `config/` classes (`S3Config`, `RedisConfig`, `SecurityConfig`, etc.) and `infrastructure/mail/EmailVerificationAdapter` (loads templates from `mail/`).

### External
HashiCorp Vault (optional), PostgreSQL, Redis, SMTP server, AWS S3.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
