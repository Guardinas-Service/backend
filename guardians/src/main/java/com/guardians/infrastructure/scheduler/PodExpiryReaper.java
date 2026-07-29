package com.guardians.infrastructure.scheduler;

import com.guardians.application.wargame.WargameFacade;
import com.guardians.domain.wargame.entity.PodType;
import com.guardians.domain.wargame.entity.RunningPod;
import com.guardians.domain.wargame.port.RunningPodPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class PodExpiryReaper {

    private final RunningPodPort runningPodPort;
    private final WargameFacade wargameFacade;

    // 일부러 트랜잭션을 걸지 않는다. 여기에 트랜잭션이 있으면 Facade의 정리 메서드가 이 트랜잭션에
    // 합류하므로, 한 파드에서 난 예외를 아래에서 잡아 삼켜도 트랜잭션은 이미 rollback-only가 되어
    // 커밋 시점에 그 배치의 성공한 삭제까지 전부 되돌아간다. 각 파드가 독립적으로 커밋되게 둔다.
    @Scheduled(fixedRate = 60_000)
    public void reapExpiredPods() {
        LocalDateTime now = LocalDateTime.now();

        // 워게임을 먼저 정리하면 그 워게임을 노리던 Kali가 연동 종료되므로, Kali 조회는 그 뒤에 다시 한다.
        for (RunningPod pod : expiredOfType(now, PodType.WARGAME)) {
            reap(pod, () -> wargameFacade.stopWargamePod(pod.getUserId(), pod.getWargameId()));
        }

        for (RunningPod pod : expiredOfType(LocalDateTime.now(), PodType.KALI)) {
            reap(pod, () -> wargameFacade.stopKaliPod(pod.getUserId()));
        }
    }

    private List<RunningPod> expiredOfType(LocalDateTime now, PodType podType) {
        return runningPodPort.findByExpiresAtBefore(now).stream()
                .filter(pod -> pod.getPodType() == podType)
                .toList();
    }

    private void reap(RunningPod pod, Runnable stopAction) {
        try {
            stopAction.run();
            log.info("만료된 인스턴스 정리 완료: podName={}, expiresAt={}", pod.getPodName(), pod.getExpiresAt());
        } catch (Exception e) {
            log.error("만료된 인스턴스 정리 실패: podName={}", pod.getPodName(), e);
        }
    }
}
