# 2주차 챌린지: Spring Boot JWT 기반 인증/인가 블로그 API

본 프로젝트는 Spring Boot의 핵심 기능인 **Spring Security**를 도입하여 **JWT(JSON Web Token)** 기반의 **Stateless 인증/인가 시스템**을 구현합니다. 사용자는 회원가입/로그인을 통해 토큰을 발급받고, 이 토큰을 사용하여 로그인 사용자만이 게시글을 생성할 수 있으며, 특히 **작성자 본인**만이 게시글을 수정 및 삭제할 수 있는 **세밀한 인가 로직**을 적용했습니다.

## 핵심 기술 스택 (Tech Stack)

| **구분**              | **기술 스택**             | **설명**                                                    |
| --------------------- | ------------------------- | ----------------------------------------------------------- |
| **Backend Framework** | **Spring Boot 3.x**       | 코어 애플리케이션 프레임워크                                |
| **Security Core**     | **Spring Security**       | 인증(Authentication) 및 인가(Authorization) 처리 프레임워크 |
| **Authentication**    | **JWT (JSON Web Token)**  | 서버에 상태를 저장하지 않는 토큰 기반 인증 방식             |
| **Cryptography**      | **BCryptPasswordEncoder** | 사용자 비밀번호를 안전하게 암호화                           |
| **JWT Library**       | **JJWT**                  | JWT 생성, 서명, 파싱 및 유효성 검증                         |
| **ORM & DB**          | Spring Data JPA, H2       | 사용자 및 게시글 데이터 관리                                |

## 주요 기능 및 Endpoints

### 1. 인증 (Authentication) 및 토큰 발행

| **기능**     | **HTTP 메서드** | **URI 패턴**       | **설명**                                    |
| ------------ | --------------- | ------------------ | ------------------------------------------- |
| **회원가입** | `POST`          | `/api/auth/signup` | 사용자 ID와 암호화된 비밀번호 저장          |
| **로그인**   | `POST`          | `/api/auth/login`  | 자격 증명 확인 후 **JWT Access Token** 발행 |

### 2. 게시글 (Post) 관리 및 인가 (Authorization)

| **기능**        | **HTTP 메서드** | **URI 패턴**      | **접근 권한**     | **설명**                                            |
| --------------- | --------------- | ----------------- | ----------------- | --------------------------------------------------- |
| **게시글 생성** | `POST`          | `/api/posts`      | **로그인 필수**   | 토큰 검증 후 게시글 생성 및 작성자 자동 할당        |
| **전체 조회**   | `GET`           | `/api/posts`      | Public (누구나)   | 모든 게시글 목록 조회                               |
| **단일 조회**   | `GET`           | `/api/posts/{id}` | Public (누구나)   | 특정 게시글 상세 조회                               |
| **게시글 수정** | `PUT`           | `/api/posts/{id}` | **작성자만 가능** | 토큰 검증 후, 로그인 사용자와 작성자 일치 여부 확인 |
| **게시글 삭제** | `DELETE`        | `/api/posts/{id}` | **작성자만 가능** | 토큰 검증 후, 로그인 사용자와 작성자 일치 여부 확인 |

---

## 보안 시스템의 핵심 구조

### 1. SecurityConfig

세션을 사용하지 않도록 (`SessionCreationPolicy.STATELESS`) 설정하고, 인증/Swagger 경로는 Public으로, 나머지 경로는 인증 필수 처리합니다.

### 2. JwtAuthenticationFilter

모든 요청(`request`) 헤더에서 JWT 토큰을 추출하고, 토큰의 유효성을 검증합니다. 유효할 경우, 해당 사용자 정보를 Security Context에 저장하여 로그인 상태를 유지합니다.

### 3. JwtTokenProvider

토큰 생성 시 사용자 정보를 담아 서명하고, 토큰 검증 시 서명을 해독하여 유효성을 확인하는 로직을 담당합니다.

### 4. AuthService

회원가입 시 **비밀번호를 암호화**하며, 로그인 시 `AuthenticationManager`를 통해 사용자를 인증하고 JWT를 발행합니다.

### 5. PostService

게시글 수정 및 삭제 메서드 내에서 **`SecurityContextHolder`**를 통해 현재 로그인된 사용자 정보를 가져와, 게시글의 작성자와 ID가 일치하는지 확인하는 **인가 로직**을 수행합니다.

## 테스트 가이드

### 1. 회원가입 및 로그인

| **단계**        | **HTTP 메서드** | **URI**            | **Body (JSON)**                                        | **설명**                                         |
| --------------- | --------------- | ------------------ | ------------------------------------------------------ | ------------------------------------------------ |
| **1. 회원가입** | `POST`          | `/api/auth/signup` | `{"username": "testuser", "password": "password1234"}` | 새로운 사용자 생성                               |
| **2. 로그인**   | `POST`          | `/api/auth/login`  | `{"username": "testuser", "password": "password1234"}` | **응답으로 JWT 토큰(`accessToken`)을 받습니다.** |

### 2. 게시글 생성 (토큰 사용)

로그인 시 발급받은 `accessToken`을 사용하여 요청합니다.

```bash
# ${JWT_TOKEN} 자리에 로그인 응답으로 받은 실제 토큰 값을 넣으세요.
curl -X POST http://localhost:8080/api/posts \
-H "Content-Type: application/json" \
-H "Authorization: Bearer ${JWT_TOKEN}" \
-d '{"title": "첫 번째 게시글", "content": "JWT 인증으로 작성한 글입니다."}'
```

### 3. 인가 테스트 (수정 시도)

- **성공 케이스**: 위에서 발급받은 토큰으로, 자신이 작성한 게시글을 수정 시도 → **성공 (HTTP 200)**
- **실패 케이스**: 토큰 없이 `/api/posts/1`에 PUT 요청 시도 → **실패 (HTTP 403 Forbidden)**
- **실패 케이스**: 다른 사용자 계정으로 로그인한 토큰을 사용하여 `/api/posts/1` 수정 시도 → **실패 (HTTP 403 Forbidden 또는 SecurityException)**
