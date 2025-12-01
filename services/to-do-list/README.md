# 1주차 챌린지: Spring Boot RESTful To-Do List CRUD API

본 프로젝트는 Spring Boot를 활용하여 기본적인 할 일 목록 (**To-Do List**)을 관리하는 **RESTful API**를 구현하는 것이 목표입니다. Spring Framework의 핵심인 **3계층 아키텍처 (Controller-Service-Repository)**와 **Spring Data JPA**를 이용한 데이터베이스 연동 및 CRUD(Create, Read, Update, Delete) 기능을 구현합니다.

## 🛠️ 기술 스택 (Tech Stack)

| **구분**              | **기술 스택**                     | **설명**                               |
| --------------------- | --------------------------------- | -------------------------------------- |
| **Backend Framework** | **Spring Boot 3.x**               | 웹 애플리케이션 개발 프레임워크        |
| **Database**          | **H2 Database**                   | 개발 및 테스트용 인메모리 데이터베이스 |
| **ORM**               | **Spring Data JPA / Hibernate**   | 객체-관계 매핑 및 데이터베이스 접근    |
| **API Document**      | **Springdoc-openapi (Swagger 3)** | API 명세 자동화 및 테스트 환경 제공    |
| **Utilities**         | Lombok                            | 보일러플레이트 코드 최소화             |

## 📂 프로젝트 구조

```
src/main/java
└── com.example.todolist
    ├── controller    // HTTP 요청 처리 및 응답 (Controller)
    │   └── TodoController.java
    ├── domain        // 데이터베이스 엔티티 정의 (Entity)
    │   └── Todo.java
    ├── repository    // DB 접근 및 CRUD 작업 수행 (Repository)
    │   └── TodoRepository.java
    ├── service       // 비즈니스 로직 구현 (Service)
    │   └── TodoService.java
    └── TodoListApplication.java
```

## 💡 주요 기능 및 Endpoints

| **기능**       | **HTTP 메서드** | **URI 패턴**      | **설명**                           |
| -------------- | --------------- | ----------------- | ---------------------------------- |
| **할 일 생성** | `POST`          | `/api/todos`      | 새로운 할 일 항목을 생성합니다.    |
| **전체 조회**  | `GET`           | `/api/todos`      | 모든 할 일 목록을 반환합니다.      |
| **단일 조회**  | `GET`           | `/api/todos/{id}` | 특정 ID의 할 일 항목을 반환합니다. |
| **할 일 수정** | `PUT`           | `/api/todos/{id}` | 특정 ID의 할 일 항목을 수정합니다. |
| **할 일 삭제** | `DELETE`        | `/api/todos/{id}` | 특정 ID의 할 일 항목을 삭제합니다. |

## 📄 API 문서 (Swagger UI)

프로젝트 실행 후, 다음 경로를 통해 **Swagger UI**에 접속하여 API 명세를 확인하고 직접 테스트해볼 수 있습니다.

- **API 문서 URL:** `http://localhost:8080/swagger-ui.html`

## ⚙️ 실행 방법

1. **의존성 확인:** `build.gradle` 또는 `pom.xml`에 필요한 모든 의존성(web, jpa, h2, lombok, springdoc)이 추가되었는지 확인합니다.
2. **애플리케이션 실행:** IDE에서 `TodoListApplication` 파일을 실행합니다.
3. **API 테스트:** Postman, cURL 또는 Swagger UI를 사용하여 위에 정의된 엔드포인트들을 테스트합니다.
4. **H2 Console 확인 (선택 사항):**
   - `http://localhost:8080/h2-console` 접속
   - JDBC URL: `jdbc:h2:mem:todolist` (application.properties에 설정된 값)

## ✅ 테스트 예시 (cURL)

### 1. 할 일 생성

```bash
curl -X POST http://localhost:8080/api/todos \
-H "Content-Type: application/json" \
-d '{"content": "Swagger 적용하기"}'
```

### 2. 전체 목록 조회

```bash
curl -X GET http://localhost:8080/api/todos
```

### 3. ID 1번 항목 완료 상태로 수정

```bash
curl -X PUT http://localhost:8080/api/todos/1 \
-H "Content-Type: application/json" \
-d '{"completed": true}'
```
