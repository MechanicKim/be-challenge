package lab.jason.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lab.jason.blog.jwt.JwtAuthenticationFilter;
import lab.jason.blog.jwt.JwtTokenProvider;
import lab.jason.blog.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtTokenProvider jwtTokenProvider;
  private final CustomUserDetailsService userDetailsService;

  // SecurityConfig 생성자 주입
  public SecurityConfig(JwtTokenProvider jwtTokenProvider, CustomUserDetailsService userDetailsService) {
    this.jwtTokenProvider = jwtTokenProvider;
    this.userDetailsService = userDetailsService;
  }

  // 💡 비밀번호 암호화 도구 등록
  @Bean
  public PasswordEncoder passwordEncoder() {
    // BCrypt 알고리즘을 사용하여 비밀번호를 암호화/복호화합니다.
    return new BCryptPasswordEncoder();
  }

  // 💡 보안 필터 체인 설정
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

    http
        // JWT를 사용하므로 CSRF 보호를 비활성화합니다.
        .csrf(csrf -> csrf.disable())

        // 세션을 사용하지 않고 Stateless로 설정합니다. (JWT 핵심)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

        // HTTP 요청에 대한 접근 권한 설정
        .authorizeHttpRequests(auth -> auth
            // 1. 인증 API 및 Swagger 문서는 인증 없이 접근 허용 (Public)
            .requestMatchers("/api/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/h2-console/**").permitAll()

            // 2. GET 요청 (게시글 조회)도 인증 없이 접근 허용
            .requestMatchers("/api/posts", "/api/posts/{id}").permitAll()

            // 3. 그 외 모든 요청 (게시글 POST, PUT, DELETE 등)은 인증 필요
            .anyRequest().authenticated());

    // 추후 JWT 필터 등록 위치:
    http.addFilterBefore(
        new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService),
        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
