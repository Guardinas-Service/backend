<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# admin

## Purpose
Operational health-check service for admin dashboards — checks the status of external infra tooling used to run/deploy this platform (not the app's own health).

## Key Files
| File | Description |
|------|--------------|
| HealthCheckService.java | `@Service`; four methods (`checkArgoCDHealth`, `checkHarborHealth`, `checkGrafanaHealth`, `checkJenkinsHealth`) each call an external URL (injected via `@Value("${app.service.<name>.health.url}")`) with `RestTemplate` and parse the response into a `dto.admin.HealthCheckResponse` (`HEALTHY`/`UNHEALTHY`/`DEGRADED`/`ERROR_FETCHING`). Harbor/Grafana responses are parsed as JSON via Jackson `ObjectMapper`; Jenkins treats a 403/"authentication required" response as `DEGRADED` (server is up but needs auth) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
The four health-check URLs (`app.service.{argocd,harbor,grafana,jenkins}.health.url`) must be defined in application config/Vault — they are not present in `../../../../resources/application.yml` in this repo snapshot, implying they're supplied via Vault or another external config source in deployed environments. Adding a new external service check should follow the same pattern: an injected `@Value` URL + a method returning `HealthCheckResponse`.

### Testing Requirements
No dedicated tests; would need `RestTemplate` mocking (e.g. `MockRestServiceServer`) to test meaningfully.

### Common Patterns
Consistent try/catch structure: `HttpClientErrorException` → `ERROR_FETCHING` (or `DEGRADED` for Jenkins 403), `ResourceAccessException` → `ERROR_FETCHING` (network), generic `Exception` → `ERROR_FETCHING`.

## Dependencies

### Internal
`dto.admin.HealthCheckResponse`. Used by `../../controller/HealthCheckController`.

### External
Spring `RestTemplate` (bean defined in `config/AppConfig`), Jackson `ObjectMapper`.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
