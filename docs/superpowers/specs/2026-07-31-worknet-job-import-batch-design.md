# 워크넷 채용공고 자동 수집 배치 — 설계

## 배경 / 목적

`JobPage`(채용정보) 기능은 현재 관리자가 `/admin/jobs/create`에서 공고를 하나씩 수동 등록해야 한다.
매일 워크넷(고용24) Open API에서 보안/개발/클라우드/IT 관련 채용공고를 자동으로 가져와 쌓아주는
배치 프로그램을 추가해, 관리자 수작업 없이도 목록이 계속 채워지게 한다.

## 범위

- **포함**: 워크넷 Open API 연동, 일 1회 스케줄 배치, 기존 `Job` 테이블로의 upsert, 중복 방지.
- **제외(이번 스펙 범위 아님)**: 관리자 검토 큐, 다른 채용 소스(사람인/잡코리아/원티드) 연동,
  마감/삭제된 원본 공고를 능동적으로 비활성화하는 기능(초기 버전에서는 신규 수집만 한다).

## 데이터 소스

- **API**: 워크넷(고용24) 채용정보 Open API — `http://openapi.work.go.kr/opi/opi/opia/wantedApi.do`
  (2014년 자료 기준 확인. 고용24 통합 이후 도메인/경로가 바뀌었을 수 있어, 실제 인증키 발급 시
  `work24.go.kr`의 Open API 안내 페이지에서 최신 엔드포인트를 다시 확인해야 한다.)
- **인증**: `authKey` 파라미터 필요. **워크넷/고용24 Open API 사이트 회원가입 후 발급받은 키를
  운영자가 직접 준비해야 한다** — 이 문서 작성자가 대신 신청할 수 없다. 발급 전까지는 코드는
  작성하되 실제 호출 검증은 인증키 확보 후 진행한다.
- **주요 요청 파라미터**: `authKey`, `callTp=L`(목록), `returnType=XML`, `startPage`, `display`,
  `keyword`(검색어). 페이지당 최대 100건(`display` 상한)으로 알려져 있어, 결과가 많은 키워드는
  페이지네이션이 필요할 수 있다.
- **주요 응답 필드(확인 필요)**: `wantedAuthNo`(구인인증번호, dedup 키로 사용), `company`(회사명),
  `title`(채용제목), `sal`(급여), `region`(근무지역), `closeDt`(마감일자), `regDt`(등록일자),
  `wantedInfoUrl`(상세 URL). 고용형태/경력 등 나머지 필드명은 실제 응답을 받아본 뒤 확정한다.

## 키워드 목록

`application.yml`의 설정값으로 관리(코드 재배포 없이 목록만 조정 가능):

```yaml
worknet:
  import:
    keywords:
      # 보안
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
      # 개발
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
      # 클라우드/인프라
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
      # IT 일반
      - IT
      - 시스템엔지니어
      - 네트워크엔지니어
      - 데이터엔지니어
      - 데이터베이스관리자
      - QA엔지니어
      - 시스템관리자
```

약 45개 키워드, 일 1회 실행이라 API 호출량은 무시할 만한 수준(하루 45~수백 건 GET 요청).
키워드 간 중복 검색으로 같은 공고가 여러 번 잡히는 것은 `externalId` 중복 방지로 자연히 걸러진다.

## 아키텍처

기존 `PodExpiryReaper`(`infrastructure/scheduler`)와 동일한 패턴을 따른다.

```
JobImportScheduler (@Scheduled, 매일 06:00)
  └─ keywords 순회
       └─ WorknetJobPort.searchJobs(keyword) → WorknetJobAdapter (XML 파싱)
            └─ List<WorknetJobItem> (회사명/제목/지역/급여/마감일/상세URL/externalId)
       └─ JobFacade.importExternalJob(item) 별로 호출
            └─ externalId 존재하면 skip, 없으면 Job.builder()...save()
```

- `WorknetJobPort` (domain/job/port) — 인터페이스, `List<WorknetJobItem> searchJobs(String keyword)`
- `WorknetJobAdapter` (infrastructure/worknet) — RestClient/RestTemplate으로 XML 응답을 받아 파싱
- `JobImportScheduler` (infrastructure/scheduler) — 키워드 루프, 키워드별 실패 격리(한 키워드 실패해도
  나머지는 계속 진행 — `PodExpiryReaper.reap()`과 동일한 원칙)
- `JobFacade.importExternalJob(...)` — 신규 메서드. 기존 `createJob`과 달리 관리자 세션 검증 없음
  (배치 내부 호출), `externalId` 중복이면 조용히 skip

## 데이터 모델 변경

`Job` 엔티티에 컬럼 추가:

```java
@Column(name = "external_id", unique = true)
private String externalId; // 워크넷 구인인증번호. 수동 등록 공고는 null.
```

`externalId`가 null인 기존/수동 등록 공고는 영향 없음(unique 제약은 null 여러 개를 허용).

## 엣지 케이스 / 버그 겸사겸사 수정

- **상시채용(마감일 없음)**: 현재 `JobFacade.getJobList()`가 쓰는
  `jobPort.findByIsActiveTrueAndDeadlineAfter(LocalDate.now())`는 `deadline`이 null이면 그 공고를
  영원히 목록에서 제외시킨다(NULL 비교는 SQL에서 항상 false). 이건 자동 수집 공고뿐 아니라 기존
  수동 등록 공고에도 있던 버그라, 이번에 같이 고친다:
  `deadline IS NULL OR deadline > :now` 형태의 쿼리로 변경.

## 에러 처리

- 키워드별 API 호출 실패(타임아웃/비정상 응답/XML 파싱 실패): 로그만 남기고 다음 키워드로 진행.
- `authKey`가 설정되지 않은 경우: 배치 시작 시 한 번만 경고 로그를 남기고 그날 실행을 건너뜀
  (매일 재시도하는 것 자체는 무해하므로 별도 알림/재시도 로직은 넣지 않는다).
- 개별 공고 저장 실패(DB 제약 위반 등): 해당 공고만 건너뛰고 나머지는 계속 저장.

## 테스트 계획

- `WorknetJobAdapter`의 XML → `WorknetJobItem` 매핑을 샘플 XML 픽스처로 단위 테스트.
- `JobFacade.importExternalJob`의 중복 skip 동작을 단위 테스트(같은 externalId 두 번 호출 시 1건만 저장).
- `JobImportScheduler`는 실제 스케줄 트리거보다는 "키워드 하나 실패해도 나머지는 진행되는지"를
  목 포트로 검증.
- 실제 워크넷 API 호출 자체는 인증키 확보 전까지 통합 테스트 불가 — 인증키 확보 후 수동 1회 실행으로
  응답 필드명이 이 문서의 가정과 맞는지 확인 필요.

## 미확정/후속 확인 필요

1. 워크넷 Open API의 정확한 최신 엔드포인트 및 응답 필드명(인증키 발급 후 확인).
2. 상세 페이지에서 원문 채용공고로 이동할 `sourceUrl`을 `wantedInfoUrl` 그대로 쓸지, 워크넷 도메인이
   맞는지 확인.
3. 향후 관리자 검토 큐가 필요해지면(예: 부적절한 공고 유입 등) `isActive` 기본값을 `false`로 바꾸는
   식으로 쉽게 전환 가능하도록 설계했다.
