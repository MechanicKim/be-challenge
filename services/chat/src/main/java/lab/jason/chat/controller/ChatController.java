package lab.jason.chat.controller;

import lab.jason.chat.model.ChatMessage;
import lab.jason.chat.model.MessageType;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class ChatController {

  // 💡 메시지 발행 (Client -> Server)
  // 클라이언트가 /app/chat.sendMessage 경로로 메시지를 보냅니다.
  @MessageMapping("/chat.sendMessage")
  @SendTo("/topic/public") // 💡 메시지 처리 후 /topic/public을 구독하는 모든 클라이언트에게 브로드캐스팅합니다.
  public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {

    // 메시지 전송 시간 기록
    chatMessage.setTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

    return chatMessage;
  }

  // 💡 사용자 접속 (Client -> Server)
  // 클라이언트가 /app/chat.addUser 경로로 접속 정보를 보냅니다.
  @MessageMapping("/chat.addUser")
  @SendTo("/topic/public")
  public ChatMessage addUser(@Payload ChatMessage chatMessage,
      SimpMessageHeaderAccessor headerAccessor) {

    // WebSocket 세션에 사용자 이름을 저장하여, 퇴장 시 사용할 수 있도록 합니다.
    if (chatMessage.getType() == MessageType.JOIN) {
      headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
    }

    return chatMessage;
  }
}
