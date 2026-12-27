package com.sprint.mission.discodeit.config;

import com.sprint.mission.discodeit.security.JsonAccessDeniedHandler;
import com.sprint.mission.discodeit.security.JsonAuthenticationEntryPoint;
import com.sprint.mission.discodeit.security.JsonSessionExpiredStrategy;
import com.sprint.mission.discodeit.security.LoginFailureHandler;
import com.sprint.mission.discodeit.security.LoginSuccessHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  // 핸들러는 필드가 아니라 메서드 파라미터로 받습니다.
  // 필드로 받으면 SecurityConfig -> 핸들러 -> 서비스 -> PasswordEncoder(SecurityConfig) 순환 참조가 생깁니다.
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http,
      LoginSuccessHandler loginSuccessHandler,
      LoginFailureHandler loginFailureHandler,
      JsonAuthenticationEntryPoint authenticationEntryPoint,
      JsonAccessDeniedHandler accessDeniedHandler,
      JsonSessionExpiredStrategy sessionExpiredStrategy,
      SessionRegistry sessionRegistry,
      UserDetailsService userDetailsService,
      @Value("${discodeit.remember-me.key:}") String rememberMeKey) throws Exception {
    http
        // 로그인 요청의 remember-me=true면 쿠키를 발급하고, 세션이 없을 때 그 쿠키로 자동 로그인
        .rememberMe(remember -> {
          remember.userDetailsService(userDetailsService);
          // 키가 없으면 서버가 뜰 때마다 임의의 키를 사용(재시작하면 기존 쿠키는 무효)
          if (!rememberMeKey.isBlank()) {
            remember.key(rememberMeKey);
          }
        })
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
        // 한 계정은 한 세션만: 새로 로그인하면 기존 세션을 만료
        .sessionManagement(management -> management
            .sessionConcurrency(concurrency -> concurrency
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .sessionRegistry(sessionRegistry)
                .expiredSessionStrategy(sessionExpiredStrategy)))
        // 아래 목록을 제외한 모든 요청은 인증 필요
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.GET, "/api/auth/csrf-token").permitAll()
            .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
            .requestMatchers("/api/auth/login", "/api/auth/logout").permitAll()
            // API가 아닌 요청(프론트 정적 파일, Swagger, Actuator 등)
            .requestMatchers(new NegatedRequestMatcher(
                PathPatternRequestMatcher.pathPattern("/api/**"))).permitAll()
            .anyRequest().authenticated())
        // 미인증은 401, 권한 부족(CSRF 포함)은 403
        .exceptionHandling(handling -> handling
            .authenticationEntryPoint(authenticationEntryPoint)
            .accessDeniedHandler(accessDeniedHandler));
    return http.build();
  }

  // 로그인한 사용자와 세션 목록(메모리). 동시 로그인 제한, 세션 만료, 온라인 여부 판단에 사용
  @Bean
  public SessionRegistry sessionRegistry() {
    return new SessionRegistryImpl();
  }

  // 세션이 만료·삭제되면 SessionRegistry에도 반영되도록 이벤트를 전달
  @Bean
  public HttpSessionEventPublisher httpSessionEventPublisher() {
    return new HttpSessionEventPublisher();
  }

  // 비밀번호를 BCrypt 해시로 저장/비교 (해시 길이 60자)
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  // 권한 계층: ADMIN > CHANNEL_MANAGER > USER
  @Bean
  public RoleHierarchy roleHierarchy() {
    return RoleHierarchyImpl.withDefaultRolePrefix()
        .role("ADMIN").implies("CHANNEL_MANAGER")
        .role("CHANNEL_MANAGER").implies("USER")
        .build();
  }

  // @PreAuthorize에도 권한 계층을 적용
  @Bean
  static MethodSecurityExpressionHandler methodSecurityExpressionHandler(
      RoleHierarchy roleHierarchy) {
    DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
    handler.setRoleHierarchy(roleHierarchy);
    return handler;
  }
}
