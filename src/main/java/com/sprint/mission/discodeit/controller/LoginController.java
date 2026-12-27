package com.sprint.mission.discodeit.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class LoginController {

  // CSRF 토큰을 쿠키(XSRF-TOKEN)로 발급받는 API
  // GET 요청은 CSRF 검증 대상이 아니라 토큰이 초기화되지 않으므로, getToken()을 호출해 명시적으로 로드
  @Tag(name = "CSRF 토큰 발급")
  @GetMapping("/csrf-token")
  public ResponseEntity<Void> getCsrfToken(CsrfToken csrfToken) {
    log.debug("CSRF 토큰 요청: {}", csrfToken.getToken());
    return ResponseEntity.noContent().build();
  }

}
