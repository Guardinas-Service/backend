package com.guardians.infrastructure.persistence.wargame;

import com.guardians.domain.wargame.entity.PodType;
import com.guardians.domain.wargame.entity.RunningPod;
import com.guardians.domain.wargame.port.RunningPodPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RunningPodAdapter implements RunningPodPort {

    private final JpaRunningPodRepository jpa;

    @Override
    public Optional<RunningPod> findByUserIdAndPodType(Long userId, PodType podType) {
        return jpa.findByUserIdAndPodType(userId, podType);
    }

    @Override
    public List<RunningPod> findByExpiresAtBefore(LocalDateTime now) {
        return jpa.findByExpiresAtBefore(now);
    }

    @Override
    public void deleteByUserIdAndPodType(Long userId, PodType podType) {
        jpa.deleteByUserIdAndPodType(userId, podType);
    }

    @Override
    public RunningPod save(RunningPod runningPod) {
        return jpa.save(runningPod);
    }
}
