package com.guardians.domain.wargame.port;

import java.time.Duration;
import java.util.List;

public interface KubernetesPodPort {

    // 앱 레벨 연장 상한. 어댑터의 activeDeadlineSeconds가 이 값에서 파생되므로
    // 두 통제 장치가 서로 어긋날 수 없다.
    Duration POD_MAX_LIFETIME = Duration.ofHours(2);

    // 어댑터는 Ingress host로, Facade는 공개 URL로 쓴다. 한 곳에 둬야 둘이 어긋나지 않는다.
    // 와일드카드 DNS/TLS(*.wargames.bee-guardians.com)에 얹혀 있으므로 서브도메인 값만 바뀐다.
    String WARGAME_DOMAIN_SUFFIX = ".wargames.bee-guardians.com";

    // urlToken은 공개 Ingress host에만 쓰인다. 파드/서비스/인그레스의 K8s 리소스 이름과
    // NetworkPolicy가 물고 있는 app 레이블은 기존 규칙 그대로 유지된다.
    void createWargamePod(String podName, Long wargameId, Long userId, String namespace, String urlToken);
    boolean deleteWargamePod(String podName, String namespace);
    PodStatus getPodStatus(String podName, String namespace);
    List<RunningPodInfo> getRunningPodsByWargameId(Long wargameId, String namespace);
    void createKaliPod(Long userId, String namespace, String targetWargamePodName, String urlToken);
    boolean deleteKaliPod(Long userId, String namespace);
    PodStatus getKaliPodStatus(Long userId, String namespace);
    String internalServiceDns(Long userId, Long wargameId, String namespace);
}
