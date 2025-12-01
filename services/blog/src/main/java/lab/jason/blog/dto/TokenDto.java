package lab.jason.blog.dto;

import lombok.Getter;
import lombok.Setter;

// 로그인 성공 시 JWT를 담아 응답할 DTO
@Getter
@Setter
public class TokenDto {
  private String accessToken;
  private String tokenType = "Bearer";

  public TokenDto(String accessToken) {
    this.accessToken = accessToken;
  }
}
