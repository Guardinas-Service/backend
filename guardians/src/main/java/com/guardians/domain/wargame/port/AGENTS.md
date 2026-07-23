<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# port

## Purpose
Outbound port interfaces for the wargame domain, implemented by `infrastructure.persistence.wargame` adapters (except `KubernetesPodPort`, implemented by `infrastructure.kubernetes.KubernetesPodAdapter`). Also holds plain result-carrier types returned by these ports.

## Key Files
| File | Description |
|------|--------------|
| `WargamePort.java` | Lookup/persistence for `Wargame`; some queries return `org.springframework.data.domain.Page`. |
| `WargameFlagPort.java` | Lookup/persistence for `WargameFlag`. |
| `SolvedWargamePort.java` | Lookup/persistence for `SolvedWargame`; some queries return `Page`. |
| `BookmarkPort.java` | Lookup/persistence for `Bookmark`. |
| `WargameLikePort.java` | Lookup/persistence for `WargameLike`. |
| `ReviewPort.java` | Lookup/persistence for `Review`. |
| `CategoryPort.java` | Lookup/persistence for `Category`. |
| `KubernetesPodPort.java` | Provisions/queries per-user challenge/attack-box pod instances — the one port whose implementation talks to an orchestration system (Kubernetes) rather than a database. |
| `HotWargameResult.java` | Plain result-carrier class (not persisted) — "hot"/trending wargame projection. |
| `PodStatus.java` | `record(String status, String url)` — pod status result for `KubernetesPodPort`. |
| `RunningPodInfo.java` | `record(String podName, String creationTimestamp)` — running-pod listing result for `KubernetesPodPort`. |

## For AI Agents

### Working In This Directory
Treat pod lifecycle (create/delete/status via `KubernetesPodPort`) as a domain-level operation ("start a challenge instance for this user") even though its only implementation is entirely infrastructure-specific (fabric8 `kubernetes-client`, see `../../../infrastructure/kubernetes/AGENTS.md`).

### Testing Requirements
No port-level tests; ports are interfaces with no behavior to unit test directly.

### Common Patterns
Interface-per-aggregate, implemented 1:1 by a `*Adapter` in `infrastructure/persistence/wargame` (or `infrastructure/kubernetes` for `KubernetesPodPort`). `Page`-returning methods are an accepted `spring-data-commons` dependency leaking into the domain layer.

## Dependencies

### Internal
References `../entity` types (`Wargame`, `WargameFlag`, `SolvedWargame`, `Bookmark`, `WargameLike`, `Review`, `Category`, `Difficulty`) and `domain.user.entity.User`.

### External
`spring-data-commons` (`Page`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
