package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.dto.response.ErrorResponse;
import com.sprint.mission.discodeit.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// 만료 처리된 세션(다른 곳에서 로그인, 권한 변경)의 요청에 401로 응답합니다.
@Component
@RequiredArgsConstructor
public class JsonSessionExpiredStrategy implements SessionInformationExpiredStrategy {

  private final ObjectMapper objectMapper;

  @Override
  public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException {
    ErrorCode errorCode = ErrorCode.SESSION_EXPIRED;
    ErrorResponse body = new ErrorResponse(
        Instant.now(),
        errorCode.getHttpStatus().value(),
        errorCode.getCode(),
        errorCode.getMessage(),
        "SessionExpired",
        Map.of());

    HttpServletResponse response = event.getResponse();
    response.setStatus(errorCode.getHttpStatus().value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getWriter(), body);
  }
}
