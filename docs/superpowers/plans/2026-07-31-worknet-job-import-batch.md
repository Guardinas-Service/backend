# Worknet Job Import Batch Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a daily scheduled batch that pulls IT/security/dev/cloud job postings from the 워크넷(고용24) Open API and upserts them into the existing `Job` table, deduped by an external ID, alongside admin-created postings.

**Architecture:** Follows the existing hexagonal port/adapter style used elsewhere in this codebase (e.g. `WargamePort`/`WargameLikeAdapter`) and the existing `@Scheduled` scheduler pattern (`PodExpiryReaper`). A new `WorknetJobPort`/`WorknetJobAdapter` pair calls the external API and parses its XML response into a plain `WorknetJobItem` record; a new `JobImportScheduler` runs daily, loops over a configured keyword list, and calls a new `JobFacade.importExternalJob(...)` method that upserts by external ID.

**Tech Stack:** Spring Boot (existing), `spring-boot-starter-webflux`'s `WebClient` for the HTTP call (already a dependency — no new dependency needed), JDK's built-in `javax.xml.parsers`/DOM for XML parsing (no new dependency needed), Spring `@ConfigurationProperties` for config binding (matches the existing `AwsS3Properties` convention).

## Global Constraints

- Backend Java version: 17 (from `guardians/build.gradle` toolchain).
- Compile with: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot"` then `./gradlew compileJava` from `Guardians-backend/guardians/`.
- Run tests with: same `JAVA_HOME` export, then `./gradlew test` from `Guardians-backend/guardians/`.
- Follow the existing hexagonal layout: domain interfaces/records under `domain/job/port`, JPA/HTTP implementations under `infrastructure/...`, orchestration in `application/job/JobFacade.java`.
- No new build.gradle dependencies are needed for this feature (`spring-boot-starter-webflux` for `WebClient`, JDK `javax.xml.parsers` for XML — both already available).
- The real 워크넷 Open API `authKey` is not available during implementation (the site operator must register for one separately). Every task must produce code that compiles and is unit-testable without a live `authKey`; end-to-end verification against the real API is a manual follow-up step at the end of the plan, not a task precondition.

---

### Task 1: Add the `WorknetJobItem` record

**Files:**
- Create: `guardians/src/main/java/com/guardians/domain/job/port/WorknetJobItem.java`

**Interfaces:**
- Produces: `WorknetJobItem` record with fields `externalId, companyName, title, location, salary, employmentType, careerLevel, deadline (LocalDate, nullable), sourceUrl` — used by `WorknetJobPort` (Task 5), `WorknetJobAdapter` (Task 5), and `JobFacade.importExternalJob` (Task 3).

This is a plain data carrier with no logic, so there's no separate failing-test step — the "test" is that it compiles and later tasks can construct it.

- [ ] **Step 1: Create the record**

```java
package com.guardians.domain.job.port;

import java.time.LocalDate;

/**
 * 워크넷 Open API 응답 한 건을 표현하는 순수 데이터 객체.
 * externalId는 워크넷의 구인인증번호(wantedAuthNo) — Job.externalId 중복 방지 키로 쓰인다.
 */
public record WorknetJobItem(
        String externalId,
        String companyName,
        String title,
        String location,
        String salary,
        String employmentType,
        String careerLevel,
        LocalDate deadline,
        String sourceUrl
) {
}
```

- [ ] **Step 2: Compile to verify it builds**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew compileJava --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 3: Commit**

```bash
git add guardians/src/main/java/com/guardians/domain/job/port/WorknetJobItem.java
git commit -m "Add WorknetJobItem record for parsed worknet API results"
```

---

### Task 2: Add `Job.externalId`, fix the null-deadline query bug, add `existsByExternalId`

**Files:**
- Modify: `guardians/src/main/java/com/guardians/domain/job/entity/Job.java`
- Modify: `guardians/src/main/java/com/guardians/domain/job/port/JobPort.java`
- Modify: `guardians/src/main/java/com/guardians/infrastructure/persistence/job/JpaJobRepository.java`
- Modify: `guardians/src/main/java/com/guardians/infrastructure/persistence/job/JobAdapter.java`
- Modify: `guardians/src/main/java/com/guardians/application/job/JobFacade.java`
- Test: `guardians/src/test/java/com/guardians/infrastructure/persistence/job/JpaJobRepositoryTest.java`

**Interfaces:**
- Consumes: nothing new.
- Produces: `JobPort.existsByExternalId(String externalId): boolean` and `JobPort.findActiveJobs(LocalDate now): List<Job>` (renamed from `findByIsActiveTrueAndDeadlineAfter`, now also matches null-deadline "always active" postings) — both used by `JobFacade.importExternalJob` (Task 3) and `JobFacade.getJobList` (existing, updated here).

Today, `findByIsActiveTrueAndDeadlineAfter(LocalDate.now())` is a Spring Data derived query, which becomes SQL `deadline > :now`. In SQL, `NULL > anything` is never true, so any job with a null `deadline` (e.g. "상시채용"/always-hiring postings) silently never appears in the public list even when `isActive = true`. This affects existing manually-created postings too, and will affect every 상시채용 posting the import batch pulls in, so it's fixed here as part of adding the column this task needs anyway.

- [ ] **Step 1: Write the failing repository test**

Create `guardians/src/test/java/com/guardians/infrastructure/persistence/job/JpaJobRepositoryTest.java`:

```java
package com.guardians.infrastructure.persistence.job;

import com.guardians.domain.job.entity.Job;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class JpaJobRepositoryTest {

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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.persistence.job.JpaJobRepositoryTest" --console=plain` from `Guardians-backend/guardians/`
Expected: compile failure — `Job.builder()` has no `externalId(...)` method yet, and `JpaJobRepository` has no `findActiveJobs`/`existsByExternalId` methods yet.

- [ ] **Step 3: Add `externalId` to the `Job` entity**

In `guardians/src/main/java/com/guardians/domain/job/entity/Job.java`, add the field (after `sourceUrl`) and a unique constraint on the table:

```java
@Table(name = "jobs", uniqueConstraints = @UniqueConstraint(name = "uk_jobs_external_id", columnNames = "external_id"))
```

(replace the existing `@Table(name = "jobs")` annotation with the line above), and add the field:

```java
    // 워크넷 구인인증번호 등 외부 소스의 고유 식별자. 관리자가 수동으로 등록한 공고는 null.
    // unique 제약은 여러 행이 null인 것은 허용하므로 수동 등록 공고끼리는 충돌하지 않는다.
    @Column(name = "external_id")
    private String externalId;
```

- [ ] **Step 4: Rename and fix the repository query in `JpaJobRepository`**

Replace the contents of `guardians/src/main/java/com/guardians/infrastructure/persistence/job/JpaJobRepository.java`:

```java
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
```

- [ ] **Step 5: Update `JobPort` and `JobAdapter` to match**

In `guardians/src/main/java/com/guardians/domain/job/port/JobPort.java`, replace:

```java
    List<Job> findByIsActiveTrueAndDeadlineAfter(LocalDate now);
```

with:

```java
    List<Job> findActiveJobs(LocalDate now);
    boolean existsByExternalId(String externalId);
```

In `guardians/src/main/java/com/guardians/infrastructure/persistence/job/JobAdapter.java`, replace:

```java
    @Override
    public List<Job> findByIsActiveTrueAndDeadlineAfter(LocalDate now) {
        return jpa.findByIsActiveTrueAndDeadlineAfter(now);
    }
```

with:

```java
    @Override
    public List<Job> findActiveJobs(LocalDate now) {
        return jpa.findActiveJobs(now);
    }

    @Override
    public boolean existsByExternalId(String externalId) {
        return jpa.existsByExternalId(externalId);
    }
```

- [ ] **Step 6: Update the one call site in `JobFacade`**

In `guardians/src/main/java/com/guardians/application/job/JobFacade.java`, in `getJobList()`, replace:

```java
        return jobPort.findByIsActiveTrueAndDeadlineAfter(LocalDate.now())
```

with:

```java
        return jobPort.findActiveJobs(LocalDate.now())
```

- [ ] **Step 7: Run the test to verify it passes**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.persistence.job.JpaJobRepositoryTest" --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, both tests pass.

- [ ] **Step 8: Run the full test suite to check for regressions**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, all tests pass (including pre-existing ones — this confirms the `findByIsActiveTrueAndDeadlineAfter` rename didn't break another caller).

- [ ] **Step 9: Commit**

```bash
git add guardians/src/main/java/com/guardians/domain/job/entity/Job.java \
        guardians/src/main/java/com/guardians/domain/job/port/JobPort.java \
        guardians/src/main/java/com/guardians/infrastructure/persistence/job/JpaJobRepository.java \
        guardians/src/main/java/com/guardians/infrastructure/persistence/job/JobAdapter.java \
        guardians/src/main/java/com/guardians/application/job/JobFacade.java \
        guardians/src/test/java/com/guardians/infrastructure/persistence/job/JpaJobRepositoryTest.java
git commit -m "Add Job.externalId and fix null-deadline jobs being excluded from listings"
```

---

### Task 3: Add `JobFacade.importExternalJob` with dedup

**Files:**
- Modify: `guardians/src/main/java/com/guardians/application/job/JobFacade.java`
- Test: `guardians/src/test/java/com/guardians/application/job/JobFacadeTest.java`

**Interfaces:**
- Consumes: `WorknetJobItem` (Task 1), `JobPort.existsByExternalId`/`JobPort.save` (Task 2).
- Produces: `JobFacade.importExternalJob(WorknetJobItem item): void` — used by `JobImportScheduler` (Task 6).

- [ ] **Step 1: Write the failing test**

Create `guardians/src/test/java/com/guardians/application/job/JobFacadeTest.java`:

```java
package com.guardians.application.job;

import com.guardians.domain.job.entity.Job;
import com.guardians.domain.job.port.JobPort;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.user.port.UserPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobFacadeTest {

    @Mock
    private JobPort jobPort;

    @Mock
    private UserPort userPort;

    private JobFacade jobFacade;

    private WorknetJobItem sampleItem(String externalId) {
        return new WorknetJobItem(
                externalId,
                "가디언즈시큐리티",
                "정보보안 담당자",
                "서울",
                "회사내규에 따름",
                "정규직",
                "경력무관",
                LocalDate.now().plusDays(30),
                "https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=" + externalId
        );
    }

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        jobFacade = new JobFacade(jobPort, userPort);
    }

    @Test
    void importExternalJob_savesWhenExternalIdNotSeenBefore() {
        WorknetJobItem item = sampleItem("ext-1");
        when(jobPort.existsByExternalId("ext-1")).thenReturn(false);

        jobFacade.importExternalJob(item);

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);
        verify(jobPort).save(captor.capture());
        Job saved = captor.getValue();
        assertThat(saved.getExternalId()).isEqualTo("ext-1");
        assertThat(saved.getCompanyName()).isEqualTo("가디언즈시큐리티");
        assertThat(saved.getIsActive()).isTrue();
    }

    @Test
    void importExternalJob_skipsWhenExternalIdAlreadySeen() {
        WorknetJobItem item = sampleItem("ext-2");
        when(jobPort.existsByExternalId("ext-2")).thenReturn(true);

        jobFacade.importExternalJob(item);

        verify(jobPort, never()).save(any());
    }
}
```

Note: `JobFacade`'s constructor is generated by `@RequiredArgsConstructor` from its two `final` fields (`jobPort`, `userPort`) — check `guardians/src/main/java/com/guardians/application/job/JobFacade.java` if the constructor call above doesn't match its current fields.

- [ ] **Step 2: Run the test to verify it fails**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.application.job.JobFacadeTest" --console=plain` from `Guardians-backend/guardians/`
Expected: compile failure — `JobFacade.importExternalJob(...)` doesn't exist yet.

- [ ] **Step 3: Implement `importExternalJob`**

In `guardians/src/main/java/com/guardians/application/job/JobFacade.java`, add this method (near `createJob`):

```java
    @Transactional
    public void importExternalJob(WorknetJobItem item) {
        if (jobPort.existsByExternalId(item.externalId())) {
            return;
        }

        Job job = Job.builder()
                .companyName(item.companyName())
                .title(item.title())
                .description(item.title())
                .location(item.location())
                .employmentType(item.employmentType())
                .careerLevel(item.careerLevel())
                .salary(item.salary())
                .deadline(item.deadline())
                .sourceUrl(item.sourceUrl())
                .externalId(item.externalId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        jobPort.save(job);
    }
```

(`description` reuses `title` because the 워크넷 목록 API doesn't return a long-form description field — only the list endpoint (`callTp=L`) is used here, not the detail endpoint. This is a deliberate v1 simplification, not an oversight; note it in the class-level comment.)

Add the import at the top of the file:

```java
import com.guardians.domain.job.port.WorknetJobItem;
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.application.job.JobFacadeTest" --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, both tests pass.

- [ ] **Step 5: Commit**

```bash
git add guardians/src/main/java/com/guardians/application/job/JobFacade.java \
        guardians/src/test/java/com/guardians/application/job/JobFacadeTest.java
git commit -m "Add JobFacade.importExternalJob with external-id dedup"
```

---

### Task 4: Add `WorknetProperties` config and `application.yml` entries

**Files:**
- Create: `guardians/src/main/java/com/guardians/config/WorknetProperties.java`
- Modify: `guardians/src/main/resources/application.yml`

**Interfaces:**
- Produces: `WorknetProperties` bean with `getBaseUrl(): String`, `getAuthKey(): String`, `getImportConfig().getKeywords(): List<String>` — consumed by `WorknetJobAdapter` (Task 5) and `JobImportScheduler` (Task 6).

This task has no standalone unit test of its own — `@ConfigurationProperties` binding is exercised indirectly when Task 6's scheduler test loads it, and structurally by compiling. (Do not write a test that just asserts getters return what setters set — that tests Lombok/Java, not our logic.)

- [ ] **Step 1: Create `WorknetProperties`**

Follow the existing `AwsS3Properties` convention (`guardians/src/main/java/com/guardians/config/AwsS3Properties.java`):

```java
package com.guardians.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Getter
@Configuration
@ConfigurationProperties(prefix = "worknet")
public class WorknetProperties {
    private String baseUrl;
    private String authKey;
    private Import importConfig = new Import();

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public void setImportConfig(Import importConfig) {
        this.importConfig = importConfig;
    }

    @Getter
    public static class Import {
        private List<String> keywords = List.of();

        public void setKeywords(List<String> keywords) {
            this.keywords = keywords;
        }
    }
}
```

(the nested property is named `importConfig`/`Import` rather than `import`/`Import` because `import` is a reserved Java keyword and can't be used as a field, getter, or setter name. The getter/setter pair must both say `ImportConfig` — `getImportConfig()`/`setImportConfig(...)` — for Spring's relaxed binder to recognize them as one JavaBean property; the YAML key correspondingly uses kebab-case `import-config`, which Spring's relaxed binding maps to `importConfig` automatically — see the `application.yml` snippet below.)

- [ ] **Step 2: Add configuration to `application.yml`**

Add this new top-level block to `guardians/src/main/resources/application.yml` (after the existing `app:` block):

```yaml
worknet:
  base-url: http://openapi.work.go.kr/opi/opi/opia/wantedApi.do
  auth-key: ${WORKNET_AUTH_KEY:}
  import-config:
    keywords:
      - 정보보안
      - 모의해킹
      - 화이트해커
      - 침해대응
      - 보안관제
      - 취약점진단
      - 시큐어코딩
      - 정보보호
      - 보안엔지니어
      - 보안컨설턴트
      - 개인정보보호
      - 악성코드분석
      - 디지털포렌식
      - SOC분석
      - 모의침투
      - 백엔드개발자
      - 프론트엔드개발자
      - 풀스택개발자
      - 소프트웨어엔지니어
      - 웹개발자
      - 앱개발자
      - 서버개발자
      - 자바개발자
      - 파이썬개발자
      - React개발자
      - iOS개발자
      - 안드로이드개발자
      - 클라우드엔지니어
      - AWS
      - Azure
      - GCP
      - 클라우드아키텍트
      - DevOps
      - 인프라엔지니어
      - SRE
      - 쿠버네티스
      - 도커
      - IT
      - 시스템엔지니어
      - 네트워크엔지니어
      - 데이터엔지니어
      - 데이터베이스관리자
      - QA엔지니어
      - 시스템관리자
```

- [ ] **Step 3: Compile to verify the properties class binds without error**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew compileJava --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`

- [ ] **Step 4: Commit**

```bash
git add guardians/src/main/java/com/guardians/config/WorknetProperties.java \
        guardians/src/main/resources/application.yml
git commit -m "Add WorknetProperties config and worknet keyword list"
```

---

### Task 5: Add `WorknetJobPort`/`WorknetJobAdapter` with testable XML parsing

**Files:**
- Create: `guardians/src/main/java/com/guardians/domain/job/port/WorknetJobPort.java`
- Create: `guardians/src/main/java/com/guardians/infrastructure/worknet/WorknetJobAdapter.java`
- Test: `guardians/src/test/java/com/guardians/infrastructure/worknet/WorknetJobAdapterTest.java`

**Interfaces:**
- Consumes: `WorknetJobItem` (Task 1), `WorknetProperties` (Task 4).
- Produces: `WorknetJobPort.searchJobs(String keyword): List<WorknetJobItem>` — used by `JobImportScheduler` (Task 6).

The exact response wrapper element name from the real 워크넷 API is unconfirmed (see the design doc's "미확정" section), so the parser looks for `<wanted>` elements anywhere in the document rather than assuming a specific parent path — this makes it robust to wrapper differences we can't verify yet. The per-item field tag names (`wantedAuthNo`, `company`, `title`, `sal`, `region`, `closeDt`, `wantedInfoUrl`) are the ones confirmed from public documentation; `empTpNm` (employment type) and `career` (career level) are a best-effort guess and are called out again in Task 7's manual verification step.

- [ ] **Step 1: Write the failing parsing test**

Create `guardians/src/test/java/com/guardians/infrastructure/worknet/WorknetJobAdapterTest.java`:

```java
package com.guardians.infrastructure.worknet;

import com.guardians.domain.job.port.WorknetJobItem;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorknetJobAdapterTest {

    private static final String SAMPLE_XML = """
            <result>
              <wantedRoot>
                <total>2</total>
                <wanted>
                  <wantedAuthNo>12345678</wantedAuthNo>
                  <company>가디언즈시큐리티</company>
                  <title>정보보안 담당자 채용</title>
                  <sal>회사내규에 따름</sal>
                  <region>서울 강남구</region>
                  <closeDt>2026-12-31</closeDt>
                  <regDt>2026-07-01</regDt>
                  <wantedInfoUrl>https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=12345678</wantedInfoUrl>
                  <empTpNm>정규직</empTpNm>
                  <career>경력무관</career>
                </wanted>
                <wanted>
                  <wantedAuthNo>87654321</wantedAuthNo>
                  <company>가디언즈클라우드</company>
                  <title>클라우드 엔지니어 채용</title>
                  <sal>4000만원 이상</sal>
                  <region>경기 성남시</region>
                  <closeDt></closeDt>
                  <regDt>2026-07-15</regDt>
                  <wantedInfoUrl>https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=87654321</wantedInfoUrl>
                  <empTpNm>계약직</empTpNm>
                  <career>신입</career>
                </wanted>
              </wantedRoot>
            </result>
            """;

    @Test
    void parseXml_mapsAllFieldsForEachWantedElement() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml(SAMPLE_XML);

        assertThat(items).hasSize(2);

        WorknetJobItem first = items.get(0);
        assertThat(first.externalId()).isEqualTo("12345678");
        assertThat(first.companyName()).isEqualTo("가디언즈시큐리티");
        assertThat(first.title()).isEqualTo("정보보안 담당자 채용");
        assertThat(first.salary()).isEqualTo("회사내규에 따름");
        assertThat(first.location()).isEqualTo("서울 강남구");
        assertThat(first.deadline()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(first.sourceUrl()).isEqualTo("https://www.work24.go.kr/wk/a/b/1200/wantedDetail.do?wantedAuthNo=12345678");
        assertThat(first.employmentType()).isEqualTo("정규직");
        assertThat(first.careerLevel()).isEqualTo("경력무관");
    }

    @Test
    void parseXml_blankCloseDtMeansNoDeadline() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml(SAMPLE_XML);

        WorknetJobItem second = items.get(1);
        assertThat(second.externalId()).isEqualTo("87654321");
        assertThat(second.deadline()).isNull();
    }

    @Test
    void parseXml_emptyResultReturnsEmptyList() {
        List<WorknetJobItem> items = WorknetJobAdapter.parseXml("<result><wantedRoot><total>0</total></wantedRoot></result>");

        assertThat(items).isEmpty();
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.worknet.WorknetJobAdapterTest" --console=plain` from `Guardians-backend/guardians/`
Expected: compile failure — `WorknetJobAdapter` doesn't exist yet.

- [ ] **Step 3: Create `WorknetJobPort`**

```java
package com.guardians.domain.job.port;

import java.util.List;

public interface WorknetJobPort {
    List<WorknetJobItem> searchJobs(String keyword);
}
```

- [ ] **Step 4: Implement `WorknetJobAdapter`**

```java
package com.guardians.infrastructure.worknet;

import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class WorknetJobAdapter implements WorknetJobPort {

    private static final DateTimeFormatter DEADLINE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_DISPLAY = 100;

    private final WorknetProperties worknetProperties;

    @Override
    public List<WorknetJobItem> searchJobs(String keyword) {
        if (worknetProperties.getAuthKey() == null || worknetProperties.getAuthKey().isBlank()) {
            log.warn("WORKNET_AUTH_KEY가 설정되지 않아 워크넷 채용공고 수집을 건너뜁니다.");
            return List.of();
        }

        try {
            // baseUrl이 설정값이라(고용24 통합 이후 엔드포인트가 바뀔 수 있음), 매 호출마다
            // worknetProperties에서 읽어 WebClient를 만든다 - 배치가 하루 한 번, 키워드 수십 개
            // 수준으로만 호출되므로 매번 새로 만드는 비용은 무시할 만하다.
            WebClient webClient = WebClient.create(worknetProperties.getBaseUrl());

            String xml = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("authKey", worknetProperties.getAuthKey())
                            .queryParam("callTp", "L")
                            .queryParam("returnType", "XML")
                            .queryParam("startPage", 1)
                            .queryParam("display", MAX_DISPLAY)
                            .queryParam("keyword", keyword)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseXml(xml);
        } catch (Exception e) {
            log.error("워크넷 채용공고 조회 실패: keyword={}", keyword, e);
            return List.of();
        }
    }

    /**
     * package-private이 아니라 public static인 이유: WebClient 없이 파싱 로직만 단위 테스트하기 위함
     * (WorknetJobAdapterTest 참고). 응답 래퍼 엘리먼트 이름(wantedRoot 등)은 확정되지 않아, 래퍼와
     * 무관하게 문서 전체에서 <wanted> 엘리먼트를 찾는다.
     */
    public static List<WorknetJobItem> parseXml(String xml) {
        List<WorknetJobItem> items = new ArrayList<>();
        if (xml == null || xml.isBlank()) {
            return items;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            NodeList wantedNodes = document.getElementsByTagName("wanted");
            for (int i = 0; i < wantedNodes.getLength(); i++) {
                Element wanted = (Element) wantedNodes.item(i);
                items.add(toItem(wanted));
            }
        } catch (Exception e) {
            throw new IllegalStateException("워크넷 응답 XML 파싱 실패", e);
        }

        return items;
    }

    private static WorknetJobItem toItem(Element wanted) {
        return new WorknetJobItem(
                text(wanted, "wantedAuthNo"),
                text(wanted, "company"),
                text(wanted, "title"),
                text(wanted, "region"),
                text(wanted, "sal"),
                text(wanted, "empTpNm"),
                text(wanted, "career"),
                parseDeadline(text(wanted, "closeDt")),
                text(wanted, "wantedInfoUrl")
        );
    }

    private static String text(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        String value = nodes.item(0).getTextContent();
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static LocalDate parseDeadline(String closeDt) {
        if (closeDt == null) {
            return null;
        }
        try {
            return LocalDate.parse(closeDt, DEADLINE_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }
}
```

- [ ] **Step 5: Run the test to verify it passes**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.worknet.WorknetJobAdapterTest" --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, all three tests pass.

- [ ] **Step 6: Commit**

```bash
git add guardians/src/main/java/com/guardians/domain/job/port/WorknetJobPort.java \
        guardians/src/main/java/com/guardians/infrastructure/worknet/WorknetJobAdapter.java \
        guardians/src/test/java/com/guardians/infrastructure/worknet/WorknetJobAdapterTest.java
git commit -m "Add WorknetJobAdapter with testable XML parsing"
```

---

### Task 6: Add `JobImportScheduler` with per-keyword failure isolation

**Files:**
- Create: `guardians/src/main/java/com/guardians/infrastructure/scheduler/JobImportScheduler.java`
- Test: `guardians/src/test/java/com/guardians/infrastructure/scheduler/JobImportSchedulerTest.java`

**Interfaces:**
- Consumes: `WorknetJobPort.searchJobs` (Task 5), `JobFacade.importExternalJob` (Task 3), `WorknetProperties.getImportConfig().getKeywords()` (Task 4).
- Produces: `JobImportScheduler.importJobs(): void` (the `@Scheduled` entry point; also called directly, without a running scheduler, from the test below).

- [ ] **Step 1: Write the failing test**

Create `guardians/src/test/java/com/guardians/infrastructure/scheduler/JobImportSchedulerTest.java`:

```java
package com.guardians.infrastructure.scheduler;

import com.guardians.application.job.JobFacade;
import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobImportSchedulerTest {

    @Mock
    private WorknetJobPort worknetJobPort;

    @Mock
    private JobFacade jobFacade;

    private WorknetProperties worknetProperties;
    private JobImportScheduler scheduler;

    private WorknetJobItem item(String externalId) {
        return new WorknetJobItem(externalId, "회사", "제목", "지역", "급여", "정규직", "경력무관",
                LocalDate.now().plusDays(30), "https://example.com/" + externalId);
    }

    @BeforeEach
    void setUp() {
        worknetProperties = new WorknetProperties();
        WorknetProperties.Import importConfig = new WorknetProperties.Import();
        importConfig.setKeywords(List.of("정보보안", "백엔드개발자"));
        worknetProperties.setImportConfig(importConfig);

        scheduler = new JobImportScheduler(worknetJobPort, jobFacade, worknetProperties);
    }

    @Test
    void importJobs_continuesToNextKeywordWhenOneKeywordFails() {
        when(worknetJobPort.searchJobs("정보보안")).thenThrow(new RuntimeException("워크넷 API 오류"));
        when(worknetJobPort.searchJobs("백엔드개발자")).thenReturn(List.of(item("ext-1"), item("ext-2")));

        scheduler.importJobs();

        verify(jobFacade).importExternalJob(item("ext-1"));
        verify(jobFacade).importExternalJob(item("ext-2"));
    }

    @Test
    void importJobs_callsImportExternalJobForEveryItemAcrossAllKeywords() {
        when(worknetJobPort.searchJobs("정보보안")).thenReturn(List.of(item("ext-3")));
        when(worknetJobPort.searchJobs("백엔드개발자")).thenReturn(List.of(item("ext-4")));

        scheduler.importJobs();

        verify(jobFacade, times(1)).importExternalJob(item("ext-3"));
        verify(jobFacade, times(1)).importExternalJob(item("ext-4"));
    }
}
```

Note: `WorknetJobItem` is a `record`, so `item("ext-1")` built twice with the same arguments is `equals()` to itself — `verify(jobFacade).importExternalJob(item("ext-1"))` works without a custom matcher.

- [ ] **Step 2: Run the test to verify it fails**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.scheduler.JobImportSchedulerTest" --console=plain` from `Guardians-backend/guardians/`
Expected: compile failure — `JobImportScheduler` doesn't exist yet.

- [ ] **Step 3: Implement `JobImportScheduler`**

```java
package com.guardians.infrastructure.scheduler;

import com.guardians.application.job.JobFacade;
import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobImportScheduler {

    private final WorknetJobPort worknetJobPort;
    private final JobFacade jobFacade;
    private final WorknetProperties worknetProperties;

    // 매일 새벽 6시. 한 키워드 호출이 실패해도 나머지 키워드는 계속 진행한다 (PodExpiryReaper와 동일한 원칙).
    @Scheduled(cron = "0 0 6 * * *")
    public void importJobs() {
        for (String keyword : worknetProperties.getImportConfig().getKeywords()) {
            importForKeyword(keyword);
        }
    }

    private void importForKeyword(String keyword) {
        List<WorknetJobItem> items;
        try {
            items = worknetJobPort.searchJobs(keyword);
        } catch (Exception e) {
            log.error("워크넷 채용공고 조회 실패: keyword={}", keyword, e);
            return;
        }

        int imported = 0;
        for (WorknetJobItem item : items) {
            try {
                jobFacade.importExternalJob(item);
                imported++;
            } catch (Exception e) {
                // 공고 하나가 실패해도(DB 제약 위반 등) 같은 키워드의 나머지 공고는 계속 저장한다.
                log.error("채용공고 저장 실패: externalId={}", item.externalId(), e);
            }
        }
        log.info("워크넷 채용공고 수집 완료: keyword={}, count={}", keyword, imported);
    }
}
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --tests "com.guardians.infrastructure.scheduler.JobImportSchedulerTest" --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, both tests pass.

- [ ] **Step 5: Run the full test suite**

Run: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-17.0.19.10-hotspot" && ./gradlew test --console=plain` from `Guardians-backend/guardians/`
Expected: `BUILD SUCCESSFUL`, all tests pass (this is the full feature — everything from Tasks 1-6 together).

- [ ] **Step 6: Commit**

```bash
git add guardians/src/main/java/com/guardians/infrastructure/scheduler/JobImportScheduler.java \
        guardians/src/test/java/com/guardians/infrastructure/scheduler/JobImportSchedulerTest.java
git commit -m "Add JobImportScheduler running daily with per-keyword failure isolation"
```

---

### Task 7: Manual verification against the real API (requires an authKey)

This task has no automated steps — it's a checklist for whoever holds the 워크넷/고용24 Open API `authKey`, to run once it's available. It is not blocking for merging Tasks 1-6 (everything up to here compiles, is tested, and safely no-ops without a key — see `WorknetJobAdapter.searchJobs`'s early return when `authKey` is blank).

- [ ] Set `WORKNET_AUTH_KEY` in the environment (local `.env`/`application-local.yml`, or the deployment secret store).
- [ ] Call `JobImportScheduler.importJobs()` manually once (e.g. a temporary `@PostConstruct` call, or trigger it via an admin-only debug endpoint if one exists) and inspect the `jobs` table for newly inserted rows.
- [ ] Compare the actual XML response for one keyword against `WorknetJobAdapterTest`'s `SAMPLE_XML` fixture — specifically confirm the wrapper element name, and the `empTpNm`/`career` tag names for employment type and career level (these two are the unconfirmed guesses called out in Task 5).
- [ ] If any tag names differ, update `WorknetJobAdapter.toItem(...)` and re-run `WorknetJobAdapterTest` with a corrected fixture.
- [ ] Confirm `wantedInfoUrl` is a real, publicly reachable URL (it becomes `Job.sourceUrl`, shown to end users).
