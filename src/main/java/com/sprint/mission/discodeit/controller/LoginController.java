package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.security.DiscodeitUserDetails;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class LoginController {

  private final UserService userService;
  private final AuthService authService;

  // CSRF 토큰을 쿠키(XSRF-TOKEN)로 발급받는 API
  // GET 요청은 CSRF 검증 대상이 아니라 토큰이 초기화되지 않으므로, getToken()을 호출해 명시적으로 로드
  @Tag(name = "CSRF 토큰 발급")
  @GetMapping("/csrf-token")
  public ResponseEntity<Void> getCsrfToken(CsrfToken csrfToken) {
    log.debug("CSRF 토큰 요청: {}", csrfToken.getToken());
    return ResponseEntity.noContent().build();
  }

  // 세션(JSESSIONID)으로 인증된 현재 사용자 정보 조회
  // principal의 UserDto는 로그인 시점 정보이므로 ID로 다시 조회해 최신 정보를 내려줍니다.
  @Tag(name = "현재 사용자 조회")
  @GetMapping("/me")
  public ResponseEntity<UserDto> me(@AuthenticationPrincipal DiscodeitUserDetails principal) {
    return ResponseEntity.ok(userService.find(principal.getUserDto().id()));
  }

  // 사용자 권한 변경 (ADMIN만 가능: AuthService의 @PreAuthorize로 제한)
  @Tag(name = "사용자 권한 변경")
  @PutMapping("/role")
  public ResponseEntity<UserDto> updateRole(@Valid @RequestBody UserRoleUpdateRequest request) {
    return ResponseEntity.ok(authService.updateRole(request));
  }
}
