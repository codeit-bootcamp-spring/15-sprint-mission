package com.sprint.mission.discodeit.config;

import com.sprint.mission.discodeit.entity.base.Role;
import com.sprint.mission.discodeit.entity.base.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// 애플리케이션 실행 시 ADMIN 계정이 하나도 없으면 초기 어드민 계정을 만듭니다.
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${discodeit.admin.username}")
  private String username;

  @Value("${discodeit.admin.email}")
  private String email;

  @Value("${discodeit.admin.password}")
  private String password;

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (userRepository.existsByRole(Role.ADMIN)) {
      return;
    }
    if (password.isBlank()) {
      log.warn("어드민 비밀번호(ADMIN_PASSWORD)가 없어 어드민 계정을 만들지 않습니다.");
      return;
    }
    if (userRepository.existsByUsername(username) || userRepository.existsByEmail(email)) {
      log.warn("어드민 이름 또는 이메일을 이미 사용 중이라 어드민 계정을 만들지 않습니다. username = {}", username);
      return;
    }

    User admin = new User(username, email, passwordEncoder.encode(password), null);
    admin.updateRole(Role.ADMIN);
    userRepository.save(admin);
    log.info("어드민 계정을 생성했습니다. username = {}", username);
  }
}
