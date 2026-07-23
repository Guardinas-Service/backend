<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# infrastructure

## Purpose
The outermost layer (DDD/hexagonal "adapters"). Every class here implements a `domain/*/port` interface and talks to a real external system: PostgreSQL via Spring Data JPA, the Kubernetes API via fabric8, AWS S3, and SMTP/Redis for email verification. This is the only layer allowed to depend on specific infrastructure technology.

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [kubernetes/](kubernetes/AGENTS.md) | `KubernetesPodAdapter` — implements `KubernetesPodPort`, manages per-user wargame/Kali pods, services, ingresses, and network policies via fabric8 |
| [mail/](mail/AGENTS.md) | `EmailVerificationAdapter` — implements `EmailVerificationPort` (Redis + SMTP) |
| [persistence/](persistence/AGENTS.md) | JPA `*Adapter` + `Jpa*Repository` pairs for every domain, one subpackage per domain (badge, board, job, user, wargame) |
| [s3/](s3/AGENTS.md) | `S3Service`/`S3ServiceImpl` — AWS S3 profile-image upload/delete |

## For AI Agents

### Working In This Directory
- Every `*Adapter` class should be thin: implement the corresponding `Port` interface method-for-method, delegating to a `JpaRepository` (for persistence) or an external SDK client (fabric8, AWS SDK, `JavaMailSender`). Do not add business rules here — those belong in `domain/*/service` or `application/*Facade`.
- `@Repository` is the conventional stereotype for persistence adapters; `@Service` is used for `S3ServiceImpl` and `EmailVerificationAdapter` (both still implement a domain `Port`/interface despite the `@Service` stereotype).
- When adding a new domain, create the `Jpa<Entity>Repository` (package-private `interface ... extends JpaRepository<Entity, Id>`) alongside its `<Entity>Adapter` (public, implements the domain Port, injects the Jpa repository).

### Testing Requirements
No dedicated tests for adapters currently. `WargameAdapter`/`WargameFlagAdapter`/etc. would be reasonable candidates for `@DataJpaTest` slice tests if coverage is added.

### Common Patterns
`@Repository @RequiredArgsConstructor class XAdapter implements XPort { private final JpaXRepository jpa; ... }`, with each interface method delegating almost 1:1 to the Jpa repository.

## Dependencies

### Internal
Implements interfaces from `../domain/*/port`. Injected into `../application/*Facade` classes (via the Port interface, not the concrete Adapter type).

### External
Spring Data JPA, PostgreSQL driver, fabric8 `kubernetes-client`, AWS S3 SDK v2, Spring Mail, Spring Data Redis.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
