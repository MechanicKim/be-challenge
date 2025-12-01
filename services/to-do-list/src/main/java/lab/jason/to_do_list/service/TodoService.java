package lab.jason.to_do_list.service;

import lab.jason.to_do_list.domain.Todo;
import lab.jason.to_do_list.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true) // 읽기 전용 트랜잭션 기본 설정
public class TodoService {

  private final TodoRepository todoRepository;

  public TodoService(TodoRepository todoRepository) {
    this.todoRepository = todoRepository;
  }

  // 1. CREATE
  @Transactional
  public Todo createTodo(String content) {
    Todo todo = new Todo(content);
    return todoRepository.save(todo);
  }

  // 2. READ All
  public List<Todo> findAllTodos() {
    return todoRepository.findAll();
  }

  // 3. READ One
  public Todo findTodoById(Long id) {
    return todoRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));
  }

  // 4. UPDATE
  @Transactional
  public Todo updateTodo(Long id, String newContent, Boolean isCompleted) {
    Todo todo = findTodoById(id); // 먼저 항목을 찾습니다.

    if (newContent != null) {
      todo.setContent(newContent);
    }
    if (isCompleted != null) {
      todo.setCompleted(isCompleted);
    }

    // save를 호출하지 않아도 @Transactional에 의해 변경이 감지되어 DB에 반영됩니다.
    // 명시적으로 save를 호출할 수도 있습니다. (todoRepository.save(todo);)
    return todo;
  }

  // 5. DELETE
  @Transactional
  public void deleteTodo(Long id) {
    todoRepository.deleteById(id);
  }
}
