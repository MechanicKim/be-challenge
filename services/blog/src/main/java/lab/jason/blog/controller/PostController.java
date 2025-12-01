package lab.jason.blog.controller;

import lab.jason.blog.dto.PostRequestDto;
import lab.jason.blog.dto.PostResponseDto;
import lab.jason.blog.service.PostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/posts")
@Tag(name = "게시글 관리", description = "게시글 CRUD 및 인가 처리")
public class PostController {

  private final PostService postService;

  public PostController(PostService postService) {
    this.postService = postService;
  }

  // 1. CREATE (로그인 필요)
  @PostMapping
  public ResponseEntity<PostResponseDto> createPost(@RequestBody PostRequestDto dto) {
    PostResponseDto response = new PostResponseDto(postService.createPost(dto));
    return ResponseEntity.ok(response);
  }

  // 2. READ All (Public)
  @GetMapping
  public ResponseEntity<List<PostResponseDto>> getAllPosts() {
    return ResponseEntity.ok(postService.findAllPosts());
  }

  // 3. READ One (Public)
  @GetMapping("/{id}")
  public ResponseEntity<PostResponseDto> getPostById(@PathVariable Long id) {
    return ResponseEntity.ok(postService.findPostById(id));
  }

  // 4. UPDATE (로그인 및 작성자 권한 필요)
  @PutMapping("/{id}")
  public ResponseEntity<PostResponseDto> updatePost(@PathVariable Long id, @RequestBody PostRequestDto dto) {
    PostResponseDto response = postService.updatePost(id, dto);
    return ResponseEntity.ok(response);
  }

  // 5. DELETE (로그인 및 작성자 권한 필요)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePost(@PathVariable Long id) {
    postService.deletePost(id);
    return ResponseEntity.noContent().build(); // 204 No Content
  }
}
