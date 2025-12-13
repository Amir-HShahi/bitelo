package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to change username")
public record UsernameChangeRequest(
        @NotBlank
        @Schema(description = "The new username to be set", example = "new_username_123") 
        String newUsername) {
}
