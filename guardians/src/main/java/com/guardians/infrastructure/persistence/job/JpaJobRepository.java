package com.guardians.infrastructure.persistence.job;

import com.guardians.domain.job.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
interface JpaJobRepository extends JpaRepository<Job, Long> {

    // deadline이 null인 공고(상시채용)는 "now 초과"가 아니라 "항상 활성"으로 취급한다.
    // 예전 findByIsActiveTrueAndDeadlineAfter는 SQL의 NULL > :now가 항상 false라서
    // 상시채용 공고를 영원히 목록에서 빠뜨리는 버그가 있었다.
    @Query("SELECT j FROM Job j WHERE j.isActive = true AND (j.deadline IS NULL OR j.deadline > :now)")
    List<Job> findActiveJobs(@Param("now") LocalDate now);

    Optional<Job> findByIdAndIsActiveTrue(Long id);

    boolean existsByExternalId(String externalId);
}
