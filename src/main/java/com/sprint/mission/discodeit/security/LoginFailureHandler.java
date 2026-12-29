package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.dto.response.ErrorResponse;
import com.sprint.mission.discodeit.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// 인증 실패 시 401 ErrorResponse로 응답합니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {

  private final ObjectMapper objectMapper;

  @Override
  public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
      AuthenticationException exception) throws IOException {
    ErrorCode errorCode = ErrorCode.INVALID_CREDENTIALS;
    log.warn("로그인 실패 : {}", exception.getClass().getSimpleName());

    // 아이디가 틀렸는지 비밀번호가 틀렸는지 구분해서 알려주지 않습니다.
    ErrorResponse body = new ErrorResponse(
        Instant.now(),
        HttpStatus.UNAUTHORIZED.value(),
        errorCode.getCode(),
        errorCode.getMessage(),
        exception.getClass().getSimpleName(),
        Map.of());

    response.setStatus(HttpStatus.UNAUTHORIZED.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    response.setCharacterEncoding("UTF-8");
    objectMapper.writeValue(response.getWriter(), body);
  }
}
