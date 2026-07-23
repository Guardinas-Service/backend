<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# Guardians-backend

## Purpose
Independent git repository (nested inside the `guardians-service` multi-repo workspace) containing the BeeGuardians REST API: a Spring Boot 3 / Java 17 backend for a security-training / CTF platform (wargames, boards/Q&A, badges, job postings, rankings, user management). Uses a layered/hexagonal-ish architecture (controller → application(facade) → domain(entity+port) → infrastructure(adapter)) backed by PostgreSQL and Redis. The actual Gradle project lives in the `guardians/` subdirectory; this top level only holds repo-wide docs, CI config, and PR templates.

## Key Files
| File | Description |
|------|--------------|
| Jenkinsfile | Kubernetes-agent Jenkins pipeline: builds a Docker image via Kaniko, pushes to Harbor, then patches the deployment manifest in the `Guardians-Infra` repo and pushes to `dev-v2` |
| README.md | High-level tech stack overview (Java 17, Spring Boot 3, PostgreSQL, Redis, Gradle, Docker/K8s, Jenkins/GitHub Actions, Swagger, OpenTelemetry) |
| REFACTORING_REPORT.md | Detailed report (Korean) documenting the DDD + Facade + DIP refactor: rationale, before/after package structure, and per-domain migration notes — the best single reference for understanding the current architecture |
| .claudeignore | Ignore rules for build output, IDE files, logs, and secrets when an AI agent scans this repo |
| .gitignore | Standard git ignore rules |

## Subdirectories
| Directory | Purpose |
|-----------|---------|
| [guardians/](guardians/AGENTS.md) | The actual Gradle project root (Spring Boot application source, build config, Docker) |
| [.github/](.github/AGENTS.md) | GitHub-specific repo config (PR template) |
| [PR/](PR/AGENTS.md) | Archived pull request description write-ups documenting past refactors |

## For AI Agents

### Working In This Directory
This top level is documentation/CI only — no application code. Application changes belong under `guardians/`. When making architectural changes, cross-check `REFACTORING_REPORT.md` first since it documents the intended dependency direction (`Controller → Facade → Port ← Adapter → JpaRepository`) and several deliberate design trade-offs (e.g., `BadgeFacade` injected into `WargameFacade`, `Page`/`Pageable` in port signatures).

### Testing Requirements
No tests live at this level. See `guardians/src/test/AGENTS.md`.

### Common Patterns
N/A — non-code directory.

## Dependencies

### Internal
None — this is the repo root.

### External
CI/CD depends on Harbor (image registry), the `Guardians-Infra` GitHub repo (deployment manifests, cloned/pushed by Jenkins), and Slack (build notifications).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
