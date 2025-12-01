package lab.jason.blog.service;

import lab.jason.blog.domain.Role;
import lab.jason.blog.domain.User;
import lab.jason.blog.dto.AuthRequestDto;
import lab.jason.blog.jwt.JwtTokenProvider;
import lab.jason.blog.repository.UserRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenProvider jwtTokenProvider;
  private final AuthenticationManagerBuilder authenticationManagerBuilder; // 인증 처리 매니저

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
      JwtTokenProvider jwtTokenProvider, AuthenticationManagerBuilder authenticationManagerBuilder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenProvider = jwtTokenProvider;
    this.authenticationManagerBuilder = authenticationManagerBuilder;
  }

  /** 회원가입 */
  public User signup(AuthRequestDto request) {
    if (userRepository.findByUsername(request.getUsername()).isPresent()) {
      throw new IllegalArgumentException("이미 사용 중인 사용자 ID입니다.");
    }

    // 🚨 비밀번호 암호화 후 저장
    User newUser = new User(
        request.getUsername(),
        passwordEncoder.encode(request.getPassword()), // 암호화!
        Role.ROLE_USER);
    return userRepository.save(newUser);
  }

  /** 로그인 및 토큰 발급 */
  public String login(AuthRequestDto request) {
    // 1. AuthenticationToken 생성 (아직 인증되지 않은 객체)
    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
        request.getUsername(), request.getPassword());

    // 2. 실제 인증 작업 (CustomUserDetailsService의 loadUserByUsername 실행)
    // 이 시점에 비밀번호 비교도 이루어집니다.
    Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);

    // 3. Security Context에 인증 정보 저장 (선택적)
    SecurityContextHolder.getContext().setAuthentication(authentication);

    // 4. JWT 토큰 생성 및 반환
    return jwtTokenProvider.createToken(authentication);
  }
}
