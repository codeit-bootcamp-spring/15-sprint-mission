package com.sprint.mission.discodeit.security;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;

// SessionRegistry에서 특정 사용자의 세션을 다룹니다.
@Component
@RequiredArgsConstructor
public class UserSessions {

  private final SessionRegistry sessionRegistry;

  // 만료되지 않은 세션이 있으면 로그인 상태
  public boolean isOnline(UUID userId) {
    return !activeSessions(userId).isEmpty();
  }

  public void expire(UUID userId) {
    activeSessions(userId).forEach(SessionInformation::expireNow);
  }

  private List<SessionInformation> activeSessions(UUID userId) {
    return sessionRegistry.getAllPrincipals().stream()
        .filter(principal -> principal instanceof DiscodeitUserDetails details
            && details.getUserDto().id().equals(userId))
        .flatMap(principal -> sessionRegistry.getAllSessions(principal, false).stream())
        .toList();
  }
}
