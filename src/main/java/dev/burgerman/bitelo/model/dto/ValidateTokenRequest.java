package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request DTO for validating an access token.") 
public record ValidateTokenRequest(

        @Schema(description = "The access token to be validated.", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        @NotBlank 
        String accessToken) {
}
