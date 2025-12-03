# 3주차 챌린지: Spring Boot 비동기 & 외부 통합 (환율 대시보드 API)

본 프로젝트는 **스케줄링** 기능을 사용하여 **외부 REST API (한국수출입은행 환율 API)**의 데이터를 주기적으로 수집하고, 수집된 데이터를 데이터베이스에 저장(Upsert)한 뒤, 이를 REST API 형태로 제공하는 **데이터 파이프라인**을 구현하는 것이 목표입니다. 이를 통해 **비동기 HTTP 통신** 및 **자동화된 배치/스케줄링** 능력을 향상시켰습니다.

---

### 핵심 기술 스택 (Tech Stack)

| **구분** | **기술 스택** | **설명** |
| --- | --- | --- |
| **HTTP Client** | **Spring WebClient** | 논블로킹(Non-blocking) 방식으로 외부 API와 통신 |
| **Scheduling** | **`@EnableScheduling`** | 특정 시간(매일 새벽 3시)에 데이터 수집 작업을 자동 실행 |
| **DB Operation** | **Upsert Logic** | 기존 데이터가 있으면 갱신하고, 없으면 새로 저장하는 로직 구현 |
| **ORM & DB** | Spring Data JPA, H2 | 수집된 환율 데이터의 저장 및 관리 |
| **Utilities** | Lombok | 보일러플레이트 코드 최소화 |

### 주요 기능

| **분류** | **기능** | **세부 설명** |
| --- | --- | --- |
| **데이터 수집** | **`EximApiClient`** | WebClient를 사용하여 한국수출입은행 환율 API에 접속 및 JSON 파싱 |
| **자동 실행** | **`@Scheduled`** | 매일 새벽 3시에 `fetchAndSaveRates` 메서드를 실행하여 데이터 갱신 |
| **초기 로드** | **`CommandLineRunner`** | 애플리케이션 시작 시 DB에 데이터가 없으면 즉시 초기 데이터를 로드 |
| **데이터 처리** | **Upsert 구현** | 통화 코드와 기준일을 기준으로 데이터를 조회하여, 이미 존재하면 **Update**, 없으면 **Insert** |
| **API 제공** | **환율 조회** | DB에 저장된 최신 환율 정보를 JSON 형태로 클라이언트에게 제공 (`GET /api/rates/all`) |

---

### 프로젝트 구조 (Exchange Rate 관련)

```
src/main/java
└── com.example.exchange
    ├── client        // 외부 API 호출 담당 (WebClient 사용)
    │   └── EximApiClient.java
    ├── config        // WebClient Bean 정의 및 초기 데이터 로더
    │   ├── WebClientConfig.java
    │   └── InitialDataLoader.java
    ├── controller    // DB에 저장된 데이터를 REST API로 제공
    │   └── ExchangeRateController.java
    ├── domain        // DB 엔티티 (ExchangeRate)
    │   └── ExchangeRate.java
    ├── dto           // 외부 API 응답 및 요청 DTO
    │   └── EximApiDto.java
    ├── repository    // DB 접근
    │   └── ExchangeRateRepository.java
    └── service       // 비즈니스 로직 및 스케줄러 구현
        └── ExchangeRateScheduler.java
```

### 실행 방법 및 테스트

1. **API 키 설정:** `application.properties` 파일에 발급받은 **`exchange.api.key`*를 설정합니다.
2. **애플리케이션 실행:** `@EnableScheduling`이 적용된 메인 애플리케이션을 실행합니다.
3. **초기 데이터 수집 확인:** 콘솔 로그에서 `[Startup] DB에 환율 데이터가 없습니다. 초기 데이터 수집을 시작합니다.` 메시지가 뜨고 수집이 완료되는지 확인합니다.
4. **API 테스트:** 아래 cURL 명령어를 사용하여 수집된 데이터를 조회합니다.

### 테스트 예시 (cURL)

**1. 전체 환율 정보 조회**

```bash
curl -X GET http://localhost:8080/api/rates/all
```

**예상 응답:** `ExchangeRate` 엔티티 리스트 (환율 코드, 기준일, 매매기준율 등 포함)