package lab.jason.blog.repository;

import lab.jason.blog.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
  // 💡 사용자 인증 시 username으로 DB에서 사용자 정보를 조회하기 위해 필요
  Optional<User> findByUsername(String username);
}
