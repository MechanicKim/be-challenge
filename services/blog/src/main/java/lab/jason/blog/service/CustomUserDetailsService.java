package lab.jason.blog.service;

import lab.jason.blog.domain.User;
import lab.jason.blog.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    // DB에서 사용자 이름으로 User 엔티티를 찾습니다.
    return userRepository.findByUsername(username)
        .map(this::createUserDetails)
        .orElseThrow(() -> new UsernameNotFoundException(username + " -> 데이터베이스에서 찾을 수 없습니다."));
  }

  // User 엔티티를 Spring Security가 사용하는 UserDetails 객체로 변환
  private UserDetails createUserDetails(User user) {
    // 사용자 Role(권한) 정보를 GrantedAuthority 리스트로 변환
    List<GrantedAuthority> grantedAuthorities = Collections.singletonList(
        new SimpleGrantedAuthority(user.getRole().name()));

    return new org.springframework.security.core.userdetails.User(
        user.getUsername(),
        user.getPassword(), // 이미 암호화된 비밀번호
        grantedAuthorities);
  }
}
