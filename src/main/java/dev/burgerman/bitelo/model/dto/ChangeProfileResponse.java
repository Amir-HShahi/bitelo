package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after changing profile picture")
public record ChangeProfileResponse(
    @Schema(description = "Response message")
    String message,

    @Schema(description = "New profile picture URL")
    String newProfilePictureUrl,

    @Schema(description = "New profile thumbnail URL")
    String newProfileThumbnailUrl
) {}
