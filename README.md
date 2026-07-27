# 💻 Backend Project Overview

> ⚠️ 배포/인프라는 클라우드 온리로 재설계 중입니다. 목표 아키텍처는 `Guardians-Infra` 저장소의 `AGENTS.md` ("Target Architecture — Cloud-Only Cost Optimization" 섹션)를 참고하세요.



## **1. 언어 및 프레임워크**

- **Java 17**
- **Spring Boot** 3.x (REST API 구축)
- **Spring Security** (인증 및 권한 관리, SecurityConfig 참고)
- **JPA / Hibernate** (데이터베이스 연동)
- **Spring Data** (리포지토리 추상화)



## **2. 데이터베이스**

- **PostgreSQL**
- **Redis** (캐시 및 세션 관리)



## **3. 테스트 (미정)**

- **JUnit 5** (단위 테스트)
- **Mockito** (Mocking 라이브러리)



## **4. 빌드 및 배포**

- **Gradle** (빌드 자동화)
- **Docker** (컨테이너화)
- **AWS App Runner / ECS Fargate** (배포 대상 — 상시 워밍 태스크 1개 이상 유지, K8s 밖에서 실행)
- **GitHub Actions** (CI/CD 파이프라인, 빌드 → ECR 푸시 → 배포) — 기존 Jenkins/Harbor 파이프라인 대체
- **Fabric8 Kubernetes Client** (워게임 Pod 오케스트레이션 전용 — K3s 워게임 클러스터 API 호출, 백엔드 자체는 K8s 위에서 실행되지 않음)



## **5. 로깅, 트레이싱 및 시각화**

- **Logback** / **SLF4J** (로깅)
- **Grafana, Tempo** (대시보드 시각화)
- **OpenTelemetry** (분산 트레이싱)



## **6. 기타**

- **Swagger** (API 문서화)


