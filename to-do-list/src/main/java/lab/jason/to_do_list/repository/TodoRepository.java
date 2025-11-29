package lab.jason.to_do_list.repository;

import lab.jason.to_do_list.domain.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// <엔티티 타입, PK 타입>
@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
  // JpaRepository에 기본 CRUD 메서드가 모두 포함되어 있습니다.
  // (save, findAll, findById, delete, ...)
}