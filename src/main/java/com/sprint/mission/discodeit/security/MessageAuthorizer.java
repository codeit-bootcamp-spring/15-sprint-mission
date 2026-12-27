package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.repository.MessageRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageAuthorizer {

  private final MessageRepository messageRepository;

  public boolean isAuthor(UUID messageId, UUID userId) {
    // 없는 메시지는 통과시켜서 서비스가 404로 응답하게 함
    if (!messageRepository.existsById(messageId)) {
      return true;
    }
    return messageRepository.existsByIdAndAuthorId(messageId, userId);
  }
}