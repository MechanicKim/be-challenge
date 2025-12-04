package lab.jason.chat.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatMessage {
  private MessageType type;
  private String content;
  private String sender; // 작성자 ID
  private String time; // 메시지 전송 시간 (선택 사항)
}
