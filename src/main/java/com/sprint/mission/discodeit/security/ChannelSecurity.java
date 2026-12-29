package com.sprint.mission.discodeit.security;

import com.sprint.mission.discodeit.entity.base.Channel.ChannelType;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// @PreAuthorize에서 사용하는 채널 조건
@Component("channelSecurity")
@RequiredArgsConstructor
public class ChannelSecurity {

  private final ChannelRepository channelRepository;

  // 없는 채널은 true로 통과시켜 서비스가 404를 응답하게 합니다.
  public boolean isNotPublic(UUID channelId) {
    return channelRepository.findById(channelId)
        .map(channel -> channel.getType() != ChannelType.PUBLIC)
        .orElse(true);
  }
}
