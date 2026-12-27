package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.repository.MessageRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// @PreAuthorize의 SpEL에서 @messageSecurity로 사용
@Component("messageSecurity")
@RequiredArgsConstructor
public class MessageSecurity {

  private final MessageRepository messageRepository;

  // 메시지가 없으면 통과시켜 서비스에서 404가 나가게 합니다.
  // 작성자가 탈퇴한 메시지(author == null)는 아무도 수정·삭제할 수 없습니다.
  @Transactional(readOnly = true)
  public boolean isAuthor(UUID messageId, UUID userId) {
    return messageRepository.findById(messageId)
        .map(message -> message.getAuthor() != null
            && message.getAuthor().getId().equals(userId))
        .orElse(true);
  }
}
