package com.sprint.mission.discodeit.integration;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;

// @WithMockUser로 지정한 사용자가 MockMvc 요청에도 적용되도록 연결
@TestConfiguration
class SecurityMockMvcConfig {

  @Bean
  MockMvcBuilderCustomizer securityCustomizer() {
    return builder -> builder.apply(springSecurity());
  }
}
