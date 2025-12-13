package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after changing username")
public record UsernameChangeResponse(
        @Schema(description = "The new username of the user", example = "new_username_123") String newUsername,

        @Schema(description = "A message confirming the username change", example = "Username successfully changed") String message) {

}
