package com.sprint.mission.discodeit.config;

import com.sprint.mission.discodeit.entity.Role;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }

        String username = environment.getProperty("discodeit.admin.username", "admin");
        String email = environment.getProperty("discodeit.admin.email", "admin@discodeit.local");
        if (users.existsByUsername(username) || users.existsByEmail(email)) {
            throw new IllegalStateException("관리자 계정 이름 또는 이메일이 이미 사용 중입니다. discodeit.admin 설정을 변경하세요.");
        }

        String password = environment.getProperty("discodeit.admin.password");
        boolean generated = !StringUtils.hasText(password);
        if (generated) {
            if (!environment.matchesProfiles("dev", "test") || environment.matchesProfiles("prod")) {
                throw new IllegalStateException("초기 관리자 비밀번호 DISCODEIT_ADMIN_PASSWORD를 설정하세요.");
            }
            password = UUID.randomUUID().toString();
        }

        User admin = new User(email, passwordEncoder.encode(password), username, null);
        admin.updateRole(Role.ADMIN);
        new UserStatus(admin, Instant.now());
        users.saveAndFlush(admin);
        if (generated && environment.matchesProfiles("dev")) {
            System.out.println("개발용 초기 관리자 비밀번호: " + password);
        }
    }
}
