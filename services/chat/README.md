# 4주차 챌린지: Spring Boot STOMP 기반 실시간 채팅 API

본 프로젝트는 **Spring Boot** 환경에서 **WebSocket**과 **STOMP(Simple Text Oriented Messaging Protocol)**를 활용하여 실시간 메시징 시스템을 구현하는 것이 목표입니다. 기존의 HTTP 요청-응답 방식이 아닌 **양방향(Duplex)** 통신 채널을 구축하여, 클라이언트 간의 실시간 메시지 교환을 가능하게 합니다.

## 🛠️ 핵심 기술 스택 (Tech Stack)

| **구분** | **기술 스택** | **설명** |
| --- | --- | --- |
| **Realtime** | **WebSocket** | 서버와 클라이언트 간의 지속적인 양방향 통신 |
| **Protocol** | **STOMP** | WebSocket 위에서 작동하는 메시징 프로토콜 (메시지 포맷, 구독/발행 정의) |
| **Broker** | **In-Memory Broker** | 메시지를 구독자에게 라우팅하는 내부 브로커 |
| **Client Support** | **SockJS** | WebSocket을 지원하지 않는 브라우저를 위한 폴백(Fallback) 지원 |
| **Backend** | Spring Boot | WebSocket 및 STOMP 설정을 위한 기반 프레임워크 |

## 💡 주요 기능 및 통신 경로

| **분류** | **통신 방향** | **URI / Prefix** | **설명** |
| --- | --- | --- | --- |
| **연결 (Handshake)** | Client → Server | `/ws` | 클라이언트가 서버에 WebSocket 연결을 시도하는 엔드포인트 |
| **메시지 발행** | Client → Server | `/app/**` | 클라이언트가 서버의 핸들러(`@MessageMapping`)로 메시지를 보낼 때 사용하는 접두사 |
| **메시지 구독** | Server → Client | `/topic/**` | 서버가 메시지를 해당 주제를 **구독**하는 모든 클라이언트에게 브로드캐스팅하는 접두사 |

## 📂 프로젝트 구조 (Chat 관련)

```
src/main/java
└── com.example.chat
    ├── config        // WebSocket 및 STOMP 설정
    │   └── WebSocketConfig.java
    ├── controller    // 메시지 발행 처리 핸들러 (@MessageMapping)
    │   └── ChatController.java
    └── model         // 메시지 데이터 모델
        └── ChatMessage.java
```

## ⚙️ 구현 핵심 요소

### 1. WebSocketConfig (`@EnableWebSocketMessageBroker`)

- **엔드포인트 설정:** `registry.addEndpoint("/ws").withSockJS()`를 통해 클라이언트 연결 경로를 정의하고 SockJS 폴백을 활성화했습니다.
- **브로커 설정:** `registry.enableSimpleBroker("/topic")`을 통해 인메모리 메시지 브로커를 활성화하고, `/topic` 경로로 메시지를 구독자에게 전달하도록 설정했습니다.
- **어플리케이션 접두사:** `registry.setApplicationDestinationPrefixes("/app")`을 통해 클라이언트가 서버 핸들러를 호출하는 경로(`SEND /app/chat.sendMessage`)를 정의했습니다.

### 2. ChatController (`@MessageMapping`)

- **메시지 수신:** `@MessageMapping("/chat.sendMessage")`를 통해 클라이언트의 `/app/chat.sendMessage` 요청을 받습니다.
- **메시지 전송:** 수신된 메시지를 `@SendTo("/topic/public")`을 사용하여 `/topic/public`을 구독하는 **모든 클라이언트**에게 브로드캐스팅합니다.

## 🧪 테스트 가이드 (pnpm + ESM 기반)

이 프로젝트는 STOMP 프로토콜을 사용하므로, 테스트를 위해 전용 라이브러리(SockJS, STOMP.js)를 사용합니다.

1. **클라이언트 환경 설정:**
    ```bash
    pnpm install sockjs-client stompjs
    ```
2. **연결 테스트:** Spring Boot 서버를 구동한 후, 제공된 **STOMP 라이브러리 기반 클라이언트 코드**(`stomp_client.js` 및 `index.html`)를 개발 서버(Live Server 등)를 통해 실행합니다.
3. **통신 흐름 확인:**
    - **CONNECT:** 클라이언트가 `http://localhost:8080/ws`로 연결 시작.
    - **SUBSCRIBE:** 클라이언트가 `/topic/public` 채널을 구독.
    - **SEND:** 클라이언트가 `/app/chat.sendMessage`로 메시지 발행.
    - **RECEIVE:** 서버가 `/topic/public`으로 메시지를 브로드캐스팅하여 클라이언트가 수신.