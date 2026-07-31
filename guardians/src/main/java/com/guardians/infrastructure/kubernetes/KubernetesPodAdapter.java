package com.guardians.infrastructure.kubernetes;

import com.guardians.domain.wargame.entity.Wargame;
import com.guardians.domain.wargame.port.KubernetesPodPort;
import com.guardians.domain.wargame.port.PodStatus;
import com.guardians.domain.wargame.port.RunningPodInfo;
import com.guardians.domain.wargame.port.WargamePort;
import io.fabric8.kubernetes.api.model.*;
import io.fabric8.kubernetes.api.model.networking.v1.*;
import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.ConfigBuilder;
import io.fabric8.kubernetes.client.DefaultKubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class KubernetesPodAdapter implements KubernetesPodPort {

    private final WargamePort wargamePort;

    private static final String KALI_IMAGE = "public.ecr.aws/i7t0x0a1/gaurdians/wargames:kali";
    private static final int WARGAME_CONTAINER_PORT = 8000;
    // 앱 레벨 reaper가 expiresAt의 실제 집행자이고, 이 값은 reaper가 죽었을 때만 동작하는 최후의 안전망이다.
    // 연장 상한(POD_MAX_LIFETIME)보다 유예분만큼 뒤에 두어야 정상 상황에서 kubelet이 먼저 끼어들지 않는다.
    private static final long POD_TTL_SECONDS =
            KubernetesPodPort.POD_MAX_LIFETIME.plusMinutes(5).toSeconds();

    private KubernetesClient getK8sClient() {
        if ("true".equalsIgnoreCase(System.getenv("IN_CLUSTER"))) {
            return new DefaultKubernetesClient(Config.autoConfigure(null));
        } else {
            Config config = new ConfigBuilder()
                    .withMasterUrl(System.getenv("K8S_SERVER"))
                    .withClientCertData(System.getenv("K8S_CLIENT_CERT"))
                    .withClientKeyData(System.getenv("K8S_CLIENT_KEY"))
                    .withNamespace(System.getenv("K8S_NAMESPACE"))
                    .withTrustCerts(true)
                    .build();
            return new DefaultKubernetesClient(config);
        }
    }

    @Override
    public void createWargamePod(String podName, Long wargameId, Long userId, String namespace, String urlToken) {
        try (KubernetesClient client = getK8sClient()) {
            Wargame wargame = wargamePort.findById(wargameId)
                    .orElseThrow(() -> new IllegalArgumentException("해당 워게임이 존재하지 않습니다."));
            String imageName = wargame.getDockerImageUrl();

            if (client.pods().inNamespace(namespace).withName(podName).get() != null) {
                // deleteWargamePod이 NetworkPolicy까지 마지막에 정리하므로 재생성 경로도 함께 커버된다.
                deleteWargamePod(podName, namespace);

                int retry = 0;
                while (retry < 10) {
                    boolean podDeleted = client.pods().inNamespace(namespace).withName(podName).get() == null;
                    boolean svcDeleted = client.services().inNamespace(namespace).withName("svc-" + userId + "-" + wargameId).get() == null;
                    boolean ingDeleted = client.network().v1().ingresses().inNamespace(namespace).withName("ing-" + userId + "-" + wargameId).get() == null;

                    if (podDeleted && svcDeleted && ingDeleted) break;
                    Thread.sleep(1000);
                    retry++;
                }

                if (retry == 10) throw new RuntimeException("기존 인스턴스 삭제 지연");
            }

            // 파드보다 먼저 만들어야 파드가 한순간도 정책 없는 상태로 존재하지 않는다.
            createNetworkPolicyForWargamePod(client, userId, wargameId, namespace, podName);

            try {
                Pod pod = new PodBuilder()
                        .withNewMetadata().withName(podName).addToLabels("app", podName).endMetadata()
                        .withNewSpec()
                        // 어드민이 지정한(따라서 완전히 신뢰할 수는 없는) 임의의 챌린지 이미지가 이 네임스페이스의
                        // ServiceAccount 토큰으로 K8s API를 호출하지 못하게 막는다.
                        .withAutomountServiceAccountToken(false)
                        .withActiveDeadlineSeconds(POD_TTL_SECONDS)
                        .addNewContainer()
                        .withName("main")
                        .withImage(imageName)
                        .withImagePullPolicy("Always")
                        .addNewPort().withContainerPort(8000).endPort()
                        .withNewSecurityContext()
                                .withAllowPrivilegeEscalation(false)
                                .withNewCapabilities().addToDrop("ALL").endCapabilities()
                        .endSecurityContext()
                        .withNewResources()
                                .addToLimits("memory", new Quantity("512Mi"))
                                .addToLimits("cpu", new Quantity("500m"))
                                .addToRequests("memory", new Quantity("256Mi"))
                                .addToRequests("cpu", new Quantity("250m"))
                        .endResources()
                        .endContainer()
                        .endSpec()
                        .build();
                client.pods().inNamespace(namespace).resource(pod).create();

                client.services().inNamespace(namespace).resource(
                        new ServiceBuilder()
                                .withNewMetadata().withName("svc-" + userId + "-" + wargameId).endMetadata()
                                .withNewSpec()
                                .addNewPort()
                                .withPort(80)
                                .withTargetPort(new IntOrString(8000))
                                .endPort()
                                .withSelector(Map.of("app", podName))
                                .endSpec()
                                .build()
                ).create();

                Ingress ingress = new IngressBuilder()
                        .withNewMetadata()
                        .withName("ing-" + userId + "-" + wargameId)
                        .withNamespace(namespace)
                        .endMetadata()
                        .withNewSpec()
                        .withIngressClassName("traefik")
                        .addNewRule()
                        .withHost(urlToken + WARGAME_DOMAIN_SUFFIX)
                        .withNewHttp()
                        .addNewPath()
                        .withPath("/")
                        .withPathType("Prefix")
                        .withBackend(new IngressBackendBuilder()
                                .withNewService()
                                .withName("svc-" + userId + "-" + wargameId)
                                .withNewPort().withNumber(80).endPort()
                                .endService()
                                .build())
                        .endPath()
                        .endHttp()
                        .endRule()
                        .endSpec()
                        .build();
                client.network().v1().ingresses().inNamespace(namespace).resource(ingress).create();

                Thread.sleep(3000);
            } catch (Exception e) {
                // 호출부 트랜잭션이 롤백돼도 k8s 리소스는 남는다. 추적 행 없는 미아 파드를
                // 만들지 않도록 여기서 직접 되돌린 뒤 실패를 전파한다.
                deleteWargamePod(podName, namespace);
                throw e;
            }
        } catch (Exception e) {
            throw new RuntimeException("워게임 인스턴스 생성 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteWargamePod(String podName, String namespace) {
        try (KubernetesClient client = getK8sClient()) {
            String[] parts = podName.split("-");
            String userId = parts[1];
            String wargameId = parts[2];

            // NetworkPolicy를 먼저 지우면 아직 종료 유예 중인 컨테이너가 그 사이 무방비로 노출된다.
            // 파드가 API 서버에서 실제로 사라진 것을 확인한 뒤 맨 마지막에 지운다.
            client.pods().inNamespace(namespace).withName(podName).delete();
            client.pods().inNamespace(namespace).withName(podName)
                    .waitUntilCondition(p -> p == null, 60, TimeUnit.SECONDS);

            client.services().inNamespace(namespace).withName("svc-" + userId + "-" + wargameId).delete();
            client.network().v1().ingresses().inNamespace(namespace).withName("ing-" + userId + "-" + wargameId).delete();
            client.services().inNamespace(namespace).withName("svc-" + userId + "-" + wargameId)
                    .waitUntilCondition(s -> s == null, 30, TimeUnit.SECONDS);
            client.network().v1().ingresses().inNamespace(namespace).withName("ing-" + userId + "-" + wargameId)
                    .waitUntilCondition(i -> i == null, 30, TimeUnit.SECONDS);

            client.network().v1().networkPolicies().inNamespace(namespace)
                    .withName("np-wargame-" + userId + "-" + wargameId).delete();

            return true;
        } catch (Exception e) {
            // 실패 시 NetworkPolicy는 남겨두는 쪽이 안전하다(격리가 풀린 채 방치되지 않음).
            return false;
        }
    }

    @Override
    public PodStatus getPodStatus(String podName, String namespace) {
        try (KubernetesClient client = getK8sClient()) {
            Pod pod = client.pods().inNamespace(namespace).withName(podName).get();

            if (pod == null) {
                return new PodStatus("Not Found");
            }

            if (pod.getMetadata().getDeletionTimestamp() != null) {
                return new PodStatus("Terminating");
            }

            String phase = pod.getStatus().getPhase();
            if ("Succeeded".equals(phase) || "Failed".equals(phase)) {
                return new PodStatus("Not Found");
            }

            return new PodStatus(phase);
        }
    }

    @Override
    public List<RunningPodInfo> getRunningPodsByWargameId(Long wargameId, String namespace) {
        try (KubernetesClient client = getK8sClient()) {
            return client.pods()
                    .inNamespace(namespace)
                    .list()
                    .getItems()
                    .stream()
                    .filter(pod -> {
                        String name = pod.getMetadata().getName();
                        String phase = pod.getStatus().getPhase();
                        return name.contains("-" + wargameId) && "Running".equals(phase);
                    })
                    .map(pod -> new RunningPodInfo(
                            pod.getMetadata().getName(),
                            pod.getMetadata().getCreationTimestamp()
                    ))
                    .collect(Collectors.toList());
        }
    }

    @Override
    public void createKaliPod(Long userId, String namespace, String targetWargamePodName, String urlToken) {
        try (KubernetesClient client = getK8sClient()) {
            String podName = "kali-" + userId;

            if (client.pods().inNamespace(namespace).withName(podName).get() != null) {
                deleteKaliPod(userId, namespace);
            }

            // 파드보다 먼저 만들어야 파드가 한순간도 정책 없는 상태로 존재하지 않는다.
            createNetworkPolicyForKaliPod(client, userId, namespace, targetWargamePodName);

            try {
                Pod pod = new PodBuilder()
                        .withNewMetadata().withName(podName).addToLabels("app", podName).endMetadata()
                        .withNewSpec()
                        .withAutomountServiceAccountToken(false)
                        .withActiveDeadlineSeconds(POD_TTL_SECONDS)
                        .addNewContainer()
                        .withName("main")
                        .withImage(KALI_IMAGE)
                        .addNewPort().withContainerPort(8000).endPort()
                        .withNewSecurityContext()
                                .withAllowPrivilegeEscalation(false)
                                .withNewCapabilities()
                                        .addToDrop("ALL")
                                        // 정찰 도구(nmap 등)에 필요한 raw socket만 남긴다.
                                        // NET_ADMIN(라우팅/iptables 조작)은 실제로 필요하지 않아 제거.
                                        .addToAdd("NET_RAW")
                                .endCapabilities()
                        .endSecurityContext()
                        .withNewResources()
                                .addToLimits("memory", new Quantity("512Mi"))
                                .addToLimits("cpu", new Quantity("500m"))
                                .addToRequests("memory", new Quantity("256Mi"))
                                .addToRequests("cpu", new Quantity("250m"))
                        .endResources()
                        .endContainer()
                        .endSpec()
                        .build();
                client.pods().inNamespace(namespace).resource(pod).create();

                client.services().inNamespace(namespace).resource(
                        new ServiceBuilder()
                                .withNewMetadata().withName("svc-kali-" + userId).endMetadata()
                                .withNewSpec()
                                .addNewPort().withPort(80).withTargetPort(new IntOrString(8000)).endPort()
                                .withSelector(Map.of("app", podName))
                                .endSpec()
                                .build()
                ).create();

                client.network().v1().ingresses().inNamespace(namespace).resource(
                        new IngressBuilder()
                                .withNewMetadata().withName("ing-kali-" + userId).endMetadata()
                                .withNewSpec()
                                .withIngressClassName("traefik")
                                .addNewRule()
                                .withHost(urlToken + WARGAME_DOMAIN_SUFFIX)
                                .withNewHttp()
                                .addNewPath()
                                .withPath("/")
                                .withPathType("Prefix")
                                .withBackend(new IngressBackendBuilder()
                                        .withNewService()
                                        .withName("svc-kali-" + userId)
                                        .withNewPort().withNumber(80).endPort()
                                        .endService()
                                        .build())
                                .endPath()
                                .endHttp()
                                .endRule()
                                .endSpec()
                                .build()
                ).create();

                Thread.sleep(3000);
            } catch (Exception e) {
                // 호출부 트랜잭션이 롤백돼도 k8s 리소스는 남는다. 추적 행 없는 미아 파드를
                // 만들지 않도록 여기서 직접 되돌린 뒤 실패를 전파한다.
                deleteKaliPod(userId, namespace);
                throw e;
            }
        } catch (Exception e) {
            throw new RuntimeException("칼리 리눅스 인스턴스 생성 실패: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteKaliPod(Long userId, String namespace) {
        try (KubernetesClient client = getK8sClient()) {
            String podName = "kali-" + userId;

            // NetworkPolicy를 먼저 지우면 아직 종료 유예 중인 컨테이너가 그 사이 제약 없이
            // 밖으로 나갈 수 있다. 파드가 API 서버에서 실제로 사라진 것을 확인한 뒤 맨 마지막에 지운다.
            client.pods().inNamespace(namespace).withName(podName).delete();
            client.pods().inNamespace(namespace).withName(podName)
                    .waitUntilCondition(p -> p == null, 60, TimeUnit.SECONDS);

            client.services().inNamespace(namespace).withName("svc-kali-" + userId).delete();
            client.network().v1().ingresses().inNamespace(namespace).withName("ing-kali-" + userId).delete();
            client.services().inNamespace(namespace).withName("svc-kali-" + userId)
                    .waitUntilCondition(s -> s == null, 30, TimeUnit.SECONDS);
            client.network().v1().ingresses().inNamespace(namespace).withName("ing-kali-" + userId)
                    .waitUntilCondition(i -> i == null, 30, TimeUnit.SECONDS);

            client.network().v1().networkPolicies().inNamespace(namespace).withName("np-kali-" + userId).delete();
            return true;
        } catch (Exception e) {
            // 실패 시 NetworkPolicy는 남겨두는 쪽이 안전하다(격리가 풀린 채 방치되지 않음).
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    @Override
    public PodStatus getKaliPodStatus(Long userId, String namespace) {
        try (KubernetesClient client = getK8sClient()) {
            String podName = "kali-" + userId;
            Pod pod = client.pods().inNamespace(namespace).withName(podName).get();

            if (pod == null) {
                return new PodStatus("Not Found");
            }

            if (pod.getMetadata().getDeletionTimestamp() != null) {
                return new PodStatus("Terminating");
            }

            String phase = pod.getStatus().getPhase();
            if ("Succeeded".equals(phase) || "Failed".equals(phase)) {
                return new PodStatus("Not Found");
            }

            return new PodStatus(phase);
        }
    }

    @Override
    public String internalServiceDns(Long userId, Long wargameId, String namespace) {
        return String.format("svc-%d-%d.%s.svc.cluster.local", userId, wargameId, namespace);
    }

    // 워게임 파드는 ingress와 egress를 모두 통제한다. Ingress는 Traefik(공개 URL)과 같은 유저의
    // Kali만 들여보내고 ns-wargame 안의 나머지 파드는 전부 막아, Traefik을 우회한 직접 파드 접근을 닫는다.
    // Egress는 DNS 조회만 허용한다 - 어드민이 지정한(따라서 완전히 신뢰할 수는 없는) 챌린지 이미지에서
    // RCE가 나더라도 169.254.169.254(클라우드 메타데이터), K8s API 서버, 다른 네임스페이스/유저 파드,
    // 인터넷으로 못 나가게 막기 위함이다. 특정 챌린지가 정말 외부 통신이 필요하면 이 기본값에 대한
    // 예외를 별도로 둬야 한다.
    private void createNetworkPolicyForWargamePod(KubernetesClient client, Long userId, Long wargameId,
                                                  String namespace, String wargamePodName) {
        NetworkPolicy policy = new NetworkPolicyBuilder()
                .withNewMetadata()
                .withName("np-wargame-" + userId + "-" + wargameId)
                .withNamespace(namespace)
                .endMetadata()
                .withNewSpec()
                .withPodSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("app", wargamePodName))
                        .build())
                .withPolicyTypes("Ingress", "Egress")
                .addNewIngress()
                // from 항목을 둘로 나눠야 OR로 평가된다. 한 from 안에 두 셀렉터를 같이 두면
                // AND가 되어 "kube-system 안에 있는 Kali"라는 존재하지 않는 조건이 된다.
                .addNewFrom()
                .withNamespaceSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("kubernetes.io/metadata.name", "kube-system"))
                        .build())
                .endFrom()
                .addNewFrom()
                .withPodSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("app", "kali-" + userId))
                        .build())
                .endFrom()
                .addNewPort().withProtocol("TCP").withPort(new IntOrString(WARGAME_CONTAINER_PORT)).endPort()
                .endIngress()
                .addNewEgress()
                .addNewTo()
                .withNamespaceSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("kubernetes.io/metadata.name", "kube-system"))
                        .build())
                .endTo()
                .addNewPort().withProtocol("UDP").withPort(new IntOrString(53)).endPort()
                .addNewPort().withProtocol("TCP").withPort(new IntOrString(53)).endPort()
                .endEgress()
                .endSpec()
                .build();

        client.network().v1().networkPolicies().inNamespace(namespace).resource(policy).createOrReplace();
    }

    private void createNetworkPolicyForKaliPod(KubernetesClient client, Long userId, String namespace,
                                               String targetWargamePodName) {
        String policyName = "np-kali-" + userId;
        String podLabel = "kali-" + userId;

        NetworkPolicy policy = new NetworkPolicyBuilder()
                .withNewMetadata()
                .withName(policyName)
                .withNamespace(namespace)
                .endMetadata()
                .withNewSpec()
                .withPodSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("app", podLabel))
                        .build())
                .withPolicyTypes("Egress")
                .addNewEgress()
                .addNewTo()
                .withNamespaceSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("kubernetes.io/metadata.name", "kube-system"))
                        .build())
                .endTo()
                .addNewPort().withProtocol("UDP").withPort(new IntOrString(53)).endPort()
                .addNewPort().withProtocol("TCP").withPort(new IntOrString(53)).endPort()
                .endEgress()
                .addNewEgress()
                .addNewTo()
                .withPodSelector(new LabelSelectorBuilder()
                        .withMatchLabels(Map.of("app", targetWargamePodName))
                        .build())
                .endTo()
                .addNewPort().withProtocol("TCP").withPort(new IntOrString(WARGAME_CONTAINER_PORT)).endPort()
                .endEgress()
                .endSpec()
                .build();

        client.network().v1().networkPolicies().inNamespace(namespace).resource(policy).createOrReplace();
    }
}
