package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.base.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record UserRoleUpdateRequest(

    @NotNull
    @Schema(description = "권한을 변경할 사용자 ID")
    UUID userId,

    @NotNull
    @Schema(description = "새 권한", example = "CHANNEL_MANAGER")
    Role newRole) {

}
