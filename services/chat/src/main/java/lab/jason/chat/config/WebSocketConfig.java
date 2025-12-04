package lab.jason.chat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // 🌟 STOMP 기반 메시지 브로커 활성화 🌟
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

  /**
   * 💡 WebSocket 엔드포인트 설정: 클라이언트가 서버에 연결할 경로를 정의합니다.
   */
  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
    // 클라이언트가 http://localhost:8080/ws 경로로 Handshake 연결을 시도합니다.
    // .withSockJS()는 WebSocket을 지원하지 않는 브라우저를 위한 폴백(대체) 옵션입니다.
    registry.addEndpoint("/ws")
        .setAllowedOriginPatterns("*") // CORS 허용 (*는 개발 환경에서만 사용)
        .withSockJS();
  }

  /**
   * 💡 메시지 브로커 설정: 메시지 라우팅 경로를 정의합니다.
   */
  @Override
  public void configureMessageBroker(MessageBrokerRegistry registry) {
    // 1. Application Destination Prefix (클라이언트 -> 서버)
    // 클라이언트가 서버의 @MessageMapping으로 메시지를 보낼 때 사용하는 경로 접두사.
    // 예: /app/chat.sendMessage
    registry.setApplicationDestinationPrefixes("/app");

    // 2. Simple Broker Destination Prefix (서버 -> 클라이언트)
    // 서버가 메시지를 해당 주제(Topic)를 구독하는 클라이언트들에게 전달하는 경로 접두사.
    // 예: /topic/public
    registry.enableSimpleBroker("/topic");
  }
}