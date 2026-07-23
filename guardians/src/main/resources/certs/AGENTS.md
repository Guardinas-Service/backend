<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-07-23 | Updated: 2026-07-23 -->

# certs

## Purpose
Holds the internal Harbor container registry's CA certificate so the runtime JVM trusts TLS connections to it (and to any other internal service signed by the same CA).

## Key Files
| File | Description |
|------|--------------|
| harbor-ca.crt | CA certificate imported into both the OS trust store and the JVM `cacerts` keystore during the Docker image build (see `../../../../Dockerfile`) |

## Subdirectories
None.

## For AI Agents

### Working In This Directory
This file must stay in sync with whatever CA actually signs the internal Harbor/Vault/K8s endpoints — if those certs rotate, this file needs to be updated and the Docker image rebuilt. It is referenced by an exact relative path in `../../../../Dockerfile` (`COPY src/main/resources/certs/harbor-ca.crt ...`); do not move or rename it without updating the Dockerfile.

### Testing Requirements
N/A — verify indirectly by confirming the built image can reach internal HTTPS endpoints (Vault, Harbor) without TLS errors.

### Common Patterns
N/A.

## Dependencies

### Internal
Used by `../../../../Dockerfile`'s runtime stage.

### External
Harbor registry's internal CA.

<!-- MANUAL: Any manually added notes below this line are preserved on regeneration -->
