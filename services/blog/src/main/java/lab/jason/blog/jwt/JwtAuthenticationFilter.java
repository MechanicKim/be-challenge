package lab.jason.blog.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  public static final String AUTHORIZATION_HEADER = "Authorization";
  public static final String BEARER_PREFIX = "Bearer ";

  private final JwtTokenProvider jwtTokenProvider;
  private final UserDetailsService userDetailsService;

  public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, UserDetailsService userDetailsService) {
    this.jwtTokenProvider = jwtTokenProvider;
    this.userDetailsService = userDetailsService;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    // 1. Request Header에서 토큰 추출 (예: "Bearer eyJhbGciOiJIUzUxMi...")
    String jwt = resolveToken(request);

    // 2. 토큰 유효성 검증 및 인증 처리
    if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
      // 토큰이 유효한 경우 인증 정보를 Security Context에 저장
      String username = jwtTokenProvider.getUsernameFromToken(jwt);

      // DB에서 사용자 정보 로드 (UserDetailsService 필요)
      UserDetails userDetails = userDetailsService.loadUserByUsername(username);

      // UsernamePasswordAuthenticationToken 생성 및 인증 정보 설정
      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
          userDetails.getAuthorities());

      // SecurityContextHolder에 인증 정보 저장 (로그인 처리와 동일)
      SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    filterChain.doFilter(request, response);
  }

  // HTTP Request Header에서 JWT 토큰 정보를 가져오는 헬퍼 메서드
  private String resolveToken(HttpServletRequest request) {
    String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
    if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
      return bearerToken.substring(BEARER_PREFIX.length());
    }
    return null;
  }
}
