package lab.jason.blog.service;

import lab.jason.blog.domain.Post;
import lab.jason.blog.domain.User;
import lab.jason.blog.dto.PostRequestDto;
import lab.jason.blog.dto.PostResponseDto;
import lab.jason.blog.repository.PostRepository;
import lab.jason.blog.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PostService {

  private final PostRepository postRepository;
  private final UserRepository userRepository;

  public PostService(PostRepository postRepository, UserRepository userRepository) {
    this.postRepository = postRepository;
    this.userRepository = userRepository;
  }

  // 💡 현재 로그인된 사용자 정보를 가져오는 헬퍼 메서드
  private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException("인증되지 않은 사용자입니다.");
    }

    // CustomUserDetailsService에서 저장한 UserDetails에서 username을 가져옴
    String username = ((UserDetails) authentication.getPrincipal()).getUsername();

    return userRepository.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
  }

  // 1. CREATE (게시글 생성)
  @Transactional
  public Post createPost(PostRequestDto dto) {
    User author = getCurrentUser(); // 현재 로그인된 사용자 정보를 작성자로 설정

    Post post = new Post(dto.getTitle(), dto.getContent(), author);
    return postRepository.save(post);
  }

  // 2. READ All (전체 조회)
  public List<PostResponseDto> findAllPosts() {
    return postRepository.findAll().stream()
        .map(PostResponseDto::new)
        .collect(Collectors.toList());
  }

  // 3. READ One (단일 조회)
  public PostResponseDto findPostById(Long postId) {
    Post post = postRepository.findById(postId)
        .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다. ID: " + postId));
    return new PostResponseDto(post);
  }

  // 4. UPDATE (수정) - 🚨 인가 로직 필수
  @Transactional
  public PostResponseDto updatePost(Long postId, PostRequestDto dto) {
    Post post = postRepository.findById(postId)
        .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다. ID: " + postId));

    User currentUser = getCurrentUser();

    // 🌟 인가 확인: 현재 사용자가 게시글의 작성자인지 확인
    if (!post.isAuthor(currentUser)) {
      throw new SecurityException("게시글 수정 권한이 없습니다. (작성자 불일치)");
    }

    post.update(dto.getTitle(), dto.getContent());
    return new PostResponseDto(post);
  }

  // 5. DELETE (삭제) - 🚨 인가 로직 필수
  @Transactional
  public void deletePost(Long postId) {
    Post post = postRepository.findById(postId)
        .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다. ID: " + postId));

    User currentUser = getCurrentUser();

    // 🌟 인가 확인: 현재 사용자가 게시글의 작성자인지 확인
    if (!post.isAuthor(currentUser)) {
      throw new SecurityException("게시글 삭제 권한이 없습니다. (작성자 불일치)");
    }

    postRepository.delete(post);
  }
}
