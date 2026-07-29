package com.guardians.infrastructure.persistence.wargame;

import com.guardians.domain.wargame.entity.PodType;
import com.guardians.domain.wargame.entity.RunningPod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

interface JpaRunningPodRepository extends JpaRepository<RunningPod, Long> {

    Optional<RunningPod> findByUserIdAndPodType(Long userId, PodType podType);

    List<RunningPod> findByExpiresAtBefore(LocalDateTime now);

    // 파생 delete는 EntityDeleteAction으로 큐잉되는데 Hibernate는 flush 시 INSERT를 DELETE보다
    // 먼저 실행한다. 죽은 행을 지우고 같은 (user_id, pod_type)으로 다시 만드는 경로에서
    // 유니크 제약에 걸리므로, 즉시 DB에 반영되는 벌크 삭제로 둔다.
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM RunningPod rp WHERE rp.userId = :userId AND rp.podType = :podType")
    void deleteByUserIdAndPodType(@Param("userId") Long userId, @Param("podType") PodType podType);
}
