package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.dto.response.UserDto;
import lombok.Getter;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class DiscodeitUserDetails implements UserDetails, CredentialsContainer {
    private final UserDto userDto;
    private transient String password;//직렬화 시 제외됨(Serializable로 직렬화)

    public DiscodeitUserDetails(UserDto userDto, String password) {
        this.userDto = userDto;
        this.password = password;
    }

    @Override
    public String getUsername() {
        return userDto.username();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + userDto.role().name()));
    }

    @Override
    public void eraseCredentials() {
        password = null;
    }
}
