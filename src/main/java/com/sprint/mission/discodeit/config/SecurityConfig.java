package com.sprint.mission.discodeit.config;

import com.sprint.mission.discodeit.security.JsonAuthenticationEntryPoint;
import com.sprint.mission.discodeit.security.LoginFailureHandler;
import com.sprint.mission.discodeit.security.LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

  // 핸들러는 필드가 아니라 메서드 파라미터로 받습니다.
  // 필드로 받으면 SecurityConfig -> 핸들러 -> 서비스 -> PasswordEncoder(SecurityConfig) 순환 참조가 생깁니다.
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http,
      LoginSuccessHandler loginSuccessHandler,
      LoginFailureHandler loginFailureHandler,
      JsonAuthenticationEntryPoint authenticationEntryPoint) throws Exception {
    http
        // 쿠키 기반 CSRF 토큰 저장소(HttpOnly=false)와 SPA용 처리기를 한번에 설정
        .csrf(csrf -> csrf.spa())
        // 로그인 처리를 SecurityFilterChain(UsernamePasswordAuthenticationFilter)이 담당
        .formLogin(login -> login
            .loginProcessingUrl("/api/auth/login")
            .successHandler(loginSuccessHandler)
            .failureHandler(loginFailureHandler))
        // 로그아웃은 LogoutFilter가 처리(세션 무효화, SecurityContext·CSRF 토큰 삭제)하고 204로 응답
        .logout(logout -> logout
            .logoutUrl("/api/auth/logout")
            .logoutSuccessHandler(
                new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
        // 현재 사용자 조회만 인증 필요. 전체 인가(권한) 설정 전이므로 나머지는 모두 허용
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/auth/me").authenticated()
            .anyRequest().permitAll())
        // 미인증 요청은 로그인 페이지로 리다이렉트하지 않고 401로 응답
        .exceptionHandling(handling -> handling
            .authenticationEntryPoint(authenticationEntryPoint));
    return http.build();
  }

  // 비밀번호를 BCrypt 해시로 저장/비교 (해시 길이 60자)
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
