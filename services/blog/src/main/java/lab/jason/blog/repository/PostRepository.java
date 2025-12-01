package lab.jason.blog.repository;

import lab.jason.blog.domain.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
  // JpaRepository의 기본 CRUD 기능 사용
}
