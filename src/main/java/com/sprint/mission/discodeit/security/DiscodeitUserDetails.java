package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.dto.UserDto;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// 인증 정보(Principal)에 담을 사용자 정보: UserDto와 (해시된) 비밀번호
@Getter
@RequiredArgsConstructor
public class DiscodeitUserDetails implements UserDetails {

  private final UserDto userDto;
  private final String password;

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    // hasRole("ADMIN")은 "ROLE_ADMIN" 권한을 찾으므로 접두사를 붙입니다.
    return List.of(new SimpleGrantedAuthority("ROLE_" + userDto.role()));
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return userDto.username();
  }

  // 같은 사용자는 같은 principal로 취급합니다(세션 관리에서 "한 사람"을 판별할 때 필요).
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    return o instanceof DiscodeitUserDetails other
        && Objects.equals(userDto.id(), other.userDto.id());
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(userDto.id());
  }
}
