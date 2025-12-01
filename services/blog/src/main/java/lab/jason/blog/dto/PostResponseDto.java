package lab.jason.blog.dto;

import lombok.Getter;
import lab.jason.blog.domain.Post;

// 게시글 응답 DTO (사용자 정보를 포함)
@Getter
public class PostResponseDto {
  private Long id;
  private String title;
  private String content;
  private String authorUsername; // 작성자 이름만 노출

  public PostResponseDto(Post post) {
    this.id = post.getId();
    this.title = post.getTitle();
    this.content = post.getContent();
    this.authorUsername = post.getAuthor().getUsername();
  }
}
