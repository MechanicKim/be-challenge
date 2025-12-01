package lab.jason.blog.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "users") // 테이블 이름 충돌 방지
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String username; // 사용자 ID

  @Column(nullable = false)
  private String password; // 암호화된 비밀번호

  // Simple Role (Spring Security에서 Authority 역할을 함)
  @Column(nullable = false)
  @Enumerated(EnumType.STRING) // Enum 타입을 문자열로 DB에 저장
  private Role role;

  public User(String username, String password, Role role) {
    this.username = username;
    this.password = password;
    this.role = role;
  }
}
