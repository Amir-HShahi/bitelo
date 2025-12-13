package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response DTO for validating an access token.")
public record ValidateTokenResponse(
        @Schema(description = "Indicates whether the access token is valid.", example = "true")
        boolean isValid,
        
        @Schema(description = "Additional message regarding the token validation.", example = "Token is valid.")
        String message) {
}