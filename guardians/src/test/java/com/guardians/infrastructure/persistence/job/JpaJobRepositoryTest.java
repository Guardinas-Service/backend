package com.guardians.infrastructure.persistence.job;

import com.guardians.domain.job.entity.Job;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class JpaJobRepositoryTest {

    // RedisConfig's @EnableRedisHttpSession is picked up by @DataJpaTest's component scan
    // even though @DataJpaTest excludes Redis auto-configuration, so it needs a stub bean here.
    @MockitoBean
    private RedisConnectionFactory redisConnectionFactory;

    @Autowired
    private JpaJobRepository jpaJobRepository;

    private Job job(String externalId, LocalDate deadline) {
        LocalDateTime now = LocalDateTime.now();
        return Job.builder()
                .companyName("가디언즈시큐리티")
                .title("정보보안 담당자")
                .description("설명")
                .location("서울")
                .employmentType("정규직")
                .careerLevel("경력무관")
                .salary("회사내규에 따름")
                .deadline(deadline)
                .externalId(externalId)
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    @Test
    void findActiveJobs_includesJobsWithNullDeadline() {
        jpaJobRepository.save(job("ext-no-deadline", null));
        jpaJobRepository.save(job("ext-future-deadline", LocalDate.now().plusDays(30)));
        jpaJobRepository.save(job("ext-past-deadline", LocalDate.now().minusDays(1)));

        var activeJobs = jpaJobRepository.findActiveJobs(LocalDate.now());

        assertThat(activeJobs).extracting(Job::getExternalId)
                .containsExactlyInAnyOrder("ext-no-deadline", "ext-future-deadline");
    }

    @Test
    void existsByExternalId_trueOnlyWhenPresent() {
        jpaJobRepository.save(job("ext-123", LocalDate.now().plusDays(10)));

        assertThat(jpaJobRepository.existsByExternalId("ext-123")).isTrue();
        assertThat(jpaJobRepository.existsByExternalId("does-not-exist")).isFalse();
    }
}
