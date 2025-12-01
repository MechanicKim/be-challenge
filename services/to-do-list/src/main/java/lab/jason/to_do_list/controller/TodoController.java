package lab.jason.to_do_list.controller;

import lab.jason.to_do_list.domain.Todo;
import lab.jason.to_do_list.service.TodoService;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  // --- DTO (Data Transfer Object) 정의 ---
  @Getter
  @Setter
  public static class CreateTodoRequest {
    private String content; // 요청 시 받을 데이터
  }

  @Getter
  @Setter
  public static class UpdateTodoRequest {
    private String content;
    private Boolean completed;
  }
  // ------------------------------------

  // 1. CREATE (POST)
  @PostMapping
  public ResponseEntity<Todo> createTodo(@RequestBody CreateTodoRequest request) {
    Todo todo = todoService.createTodo(request.getContent());
    return ResponseEntity.ok(todo); // HTTP 200 OK와 함께 생성된 항목 반환
  }

  // 2. READ All (GET)
  @GetMapping
  public ResponseEntity<List<Todo>> getAllTodos() {
    List<Todo> todos = todoService.findAllTodos();
    return ResponseEntity.ok(todos); // HTTP 200 OK와 함께 전체 목록 반환
  }

  // 3. READ One (GET)
  @GetMapping("/{id}")
  public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
    Todo todo = todoService.findTodoById(id);
    return ResponseEntity.ok(todo);
  }

  // 4. UPDATE (PUT/PATCH)
  @PutMapping("/{id}")
  public ResponseEntity<Todo> updateTodo(@PathVariable Long id,
      @RequestBody UpdateTodoRequest request) {
    Todo updatedTodo = todoService.updateTodo(id, request.getContent(), request.getCompleted());
    return ResponseEntity.ok(updatedTodo);
  }

  // 5. DELETE (DELETE)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
    todoService.deleteTodo(id);
    return ResponseEntity.noContent().build(); // HTTP 204 No Content 반환
  }
}
