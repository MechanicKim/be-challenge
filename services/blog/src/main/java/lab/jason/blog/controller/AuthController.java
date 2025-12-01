package lab.jason.blog.controller;

import lab.jason.blog.dto.AuthRequestDto;
import lab.jason.blog.dto.TokenDto;
import lab.jason.blog.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "인증/인가", description = "사용자 회원가입 및 로그인(JWT 발급)")
public class AuthController {
  
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  // 1. 회원가입
  @PostMapping("/signup")
  public ResponseEntity<String> signup(@RequestBody AuthRequestDto request) {
    authService.signup(request);
    return ResponseEntity.ok("회원가입이 완료되었습니다.");
  }

  // 2. 로그인 (JWT 발급)
  @PostMapping("/login")
  public ResponseEntity<TokenDto> login(@RequestBody AuthRequestDto request) {
    String jwt = authService.login(request);
    return ResponseEntity.ok(new TokenDto(jwt));
  }
}
