package com.sprint.mission.discodeit.dto.response;


import com.sprint.mission.discodeit.entity.Role;
import java.util.UUID;
public record UserDto(
        UUID id,
        String username,
        String email,
        BinaryContentDto profile,
        boolean online,
        Role role
) {
    public UserDto(UUID id, String username, String email, BinaryContentDto profile, boolean online) {
        this(id, username, email, profile, online, Role.USER);
    }
}
