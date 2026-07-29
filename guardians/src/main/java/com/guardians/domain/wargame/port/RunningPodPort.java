package com.guardians.domain.wargame.port;

import com.guardians.domain.wargame.entity.PodType;
import com.guardians.domain.wargame.entity.RunningPod;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RunningPodPort {
    Optional<RunningPod> findByUserIdAndPodType(Long userId, PodType podType);
    List<RunningPod> findByExpiresAtBefore(LocalDateTime now);
    void deleteByUserIdAndPodType(Long userId, PodType podType);
    RunningPod save(RunningPod runningPod);
}
