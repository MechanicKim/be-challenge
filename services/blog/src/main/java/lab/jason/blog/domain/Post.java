package lab.jason.blog.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Getter
@NoArgsConstructor
public class Post {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String content;

  // 💡 N:1 관계 - Post(N)는 하나의 User(1)에게 작성됨
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false) // 외래 키
  private User author; // 작성자

  public Post(String title, String content, User author) {
    this.title = title;
    this.content = content;
    this.author = author;
  }

  // 게시글 수정 (제목, 내용)
  public void update(String title, String content) {
    this.title = title;
    this.content = content;
  }

  // 💡 인가 확인을 위한 헬퍼 메서드
  public boolean isAuthor(User user) {
    return this.author.getId().equals(user.getId());
  }
}
