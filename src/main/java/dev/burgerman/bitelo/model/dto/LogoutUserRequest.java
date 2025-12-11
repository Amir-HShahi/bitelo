package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request to logout a user by invalidating their tokens")
public record LogoutUserRequest(
        @NotBlank
        @Schema(description = "Access token of the user to be logged out", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String accessToken,

        @NotBlank
        @Schema(description = "Refresh token of the user to be logged out", example = "dGhpcyBpcyBhIHJlZnJlc2ggdG9rZW4=")
        String refreshToken) {
}