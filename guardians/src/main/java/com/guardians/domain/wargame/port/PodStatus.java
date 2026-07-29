package com.guardians.domain.wargame.port;

// 공개 URL은 더 이상 파드 이름에서 유도되지 않고 RunningPod.urlToken에서 나오므로
// K8s 어댑터는 URL을 만들 수 없다. URL 조립은 토큰을 아는 Facade가 담당한다.
public record PodStatus(String status) {
}
