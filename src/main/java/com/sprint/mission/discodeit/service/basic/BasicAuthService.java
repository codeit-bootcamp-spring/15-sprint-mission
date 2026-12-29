package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.entity.base.User;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.mapper.UserMapper;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.security.UserSessions;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BasicAuthService implements AuthService {

  private final UserRepository users;
  private final UserMapper userMapper;
  private final UserSessions userSessions;

  @PreAuthorize("hasRole('ADMIN')")
  @Override
  public UserDto updateRole(UserRoleUpdateRequest request) {
    User user = users.findById(request.userId())
        .orElseThrow(() -> new UserNotFoundException(request.userId()));
    if (user.getRole() != request.newRole()) {
      user.updateRole(request.newRole());
      // 예전 권한이 남은 세션을 만료시켜 다시 로그인하게 합니다.
      userSessions.expire(user.getId());
    }
    log.info("사용자 권한 변경 : userId = {}, newRole = {}", user.getId(), request.newRole());
    return userMapper.toDto(user);
  }
}
