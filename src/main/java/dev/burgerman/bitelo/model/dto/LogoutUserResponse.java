package dev.burgerman.bitelo.model.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response after logging out a user")
public record LogoutUserResponse(
        @Schema(description = "Message indicating the logout status", example = "Logout successful")
        String message,

        @Schema(description = "Indicates whether the logout was successful", example = "true")
        boolean success,

        @Schema(description = "Timestamp when the user logged out", example = "2024-04-27T14:30:00")
        LocalDateTime loggedOutAt
) {
        public LogoutUserResponse {
                if (loggedOutAt == null) {
                        loggedOutAt = LocalDateTime.now();
                }
        }
}
