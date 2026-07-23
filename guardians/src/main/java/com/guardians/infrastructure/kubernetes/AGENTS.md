<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# kubernetes

## Purpose
Kubernetes adapter for the wargame feature — creates/manages per-user, per-wargame Kali pods, services, ingresses, and network policies on demand so users get an isolated sandbox to attack a challenge.

## Key Files
| File | Description |
|------|-------------|
| `KubernetesPodAdapter.java` | Implements `domain/wargame/port/KubernetesPodPort`. Builds a `KubernetesClient` (in-cluster config via `IN_CLUSTER` env var, or out-of-cluster via `K8S_SERVER`/`K8S_CLIENT_CERT`/`K8S_CLIENT_KEY`/`K8S_NAMESPACE` env vars). Creates the wargame's own pod (image from `Wargame.dockerImageUrl`) plus a companion Kali attacker pod (`KALI_IMAGE` constant), Service, Ingress, and NetworkPolicy resources scoped per user/wargame. |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
- `getK8sClient()` opens a new `KubernetesClient` per call and is used in try-with-resources — don't cache/reuse the client across requests.
- Config comes entirely from environment variables (no Spring `@ConfigurationProperties`) — when adding new cluster-connection parameters, follow the existing `System.getenv(...)` pattern rather than introducing a new config mechanism.
- This adapter injects `WargamePort` directly (not just the K8s client) to look up `Wargame.dockerImageUrl` before creating pods — keep that dependency if extending pod-creation logic.
- Namespace/pod naming and network policies exist for per-user isolation — any change here has security implications (a bug could let one user's pod reach another's).

### Testing Requirements
No dedicated tests; would need a fake/mock `KubernetesClient` or an integration cluster to test meaningfully.

### Common Patterns
`@Repository @RequiredArgsConstructor class KubernetesPodAdapter implements KubernetesPodPort`, fabric8 builder-style resource construction (`PodBuilder`, `ServiceBuilder`, etc. via the `io.fabric8.kubernetes.api.model.*` wildcard import).

## Dependencies

### Internal
Implements `../../domain/wargame/port/KubernetesPodPort`, `PodStatus`, `RunningPodInfo`. Depends on `../../domain/wargame/port/WargamePort` to resolve `Wargame` entities. Populates `../../dto/wargame/res/PodStatusDto` indirectly via the application layer.

### External
fabric8 `kubernetes-client` (`io.fabric8.kubernetes.client.*`, `io.fabric8.kubernetes.api.model.*`, `io.fabric8.kubernetes.api.model.networking.v1.*`).

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
