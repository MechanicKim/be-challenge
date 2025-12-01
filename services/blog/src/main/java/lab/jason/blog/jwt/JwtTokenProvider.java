package lab.jason.blog.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

  private final SecretKey key;
  private final long tokenValidityInMilliseconds;

  public JwtTokenProvider(
      @Value("${jwt.secret}") String secret,
      @Value("${jwt.token-validity-in-seconds}") long tokenValidityInSeconds) {

    // application.properties에서 secret 값을 가져와 디코딩하여 Key를 생성
    byte[] keyBytes = Decoders.BASE64.decode(secret);
    this.key = Keys.hmacShaKeyFor(keyBytes);
    this.tokenValidityInMilliseconds = tokenValidityInSeconds * 1000;
  }

  /** 토큰 생성 */
  public String createToken(Authentication authentication) {
    // UserDetails를 구현한 객체에서 사용자 정보를 가져옵니다.
    String username = ((UserDetails) authentication.getPrincipal()).getUsername();
    Date now = new Date();
    Date validity = new Date(now.getTime() + this.tokenValidityInMilliseconds);

    return Jwts.builder()
        .setSubject(username) // 토큰 주체 (여기서는 username)
        .setIssuedAt(now) // 발행 시간
        .signWith(key, SignatureAlgorithm.HS512) // 서명에 사용할 키와 알고리즘
        .setExpiration(validity) // 만료 시간
        .compact();
  }

  /** 토큰에서 사용자 이름 추출 */
  public String getUsernameFromToken(String token) {
    return Jwts.parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody()
        .getSubject();
  }

  /** 토큰 유효성 검증 */
  public boolean validateToken(String token) {
    try {
      Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
      return true;
    } catch (io.jsonwebtoken.security.SecurityException | MalformedJwtException e) {
      // 유효하지 않은 JWT 서명
    } catch (ExpiredJwtException e) {
      // 만료된 JWT 토큰
    } catch (UnsupportedJwtException e) {
      // 지원되지 않는 JWT 토큰
    } catch (IllegalArgumentException e) {
      // JWT 클레임 문자열이 비어 있음
    }
    return false;
  }
}
