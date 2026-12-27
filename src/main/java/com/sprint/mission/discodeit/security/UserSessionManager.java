package com.sprint.mission.discodeit.security;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserSessionManager {

  private final SessionRegistry sessionRegistry;

  public boolean isOnline(UUID userId) {
    return !findActiveSessions(userId).isEmpty();
  }

  public void expireSessions(UUID userId) {
    findActiveSessions(userId).forEach(SessionInformation::expireNow);
  }

  private List<SessionInformation> findActiveSessions(UUID userId) {
    return sessionRegistry.getAllPrincipals().stream()
        .filter(DiscodeitUserDetails.class::isInstance)
        .map(DiscodeitUserDetails.class::cast)
        .filter(principal -> principal.getUserDto().id().equals(userId))
        .flatMap(principal -> sessionRegistry.getAllSessions(principal, false).stream())
        .toList();
  }
}