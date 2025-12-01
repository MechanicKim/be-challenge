package lab.jason.blog.dto;

import lombok.Getter;
import lombok.Setter;

// 게시글 생성 및 수정 요청 DTO
@Getter
@Setter
public class PostRequestDto {
  private String title;
  private String content;
}
