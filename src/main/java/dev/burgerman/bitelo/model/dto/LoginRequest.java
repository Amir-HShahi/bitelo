package dev.burgerman.bitelo.model.dto;

import dev.burgerman.bitelo.model.annotation.Identifier;
import dev.burgerman.bitelo.model.annotation.Password;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request DTO for authenticating a user using phone number and password.")
public record LoginRequest(
        @Identifier
        @Schema(description = "User's registered phone number or username.", example = "+989123456789 or john_doe")
        String identifier,

        @Password
        @Schema(description = "User's password.", example = "P@ssw0rd123")
        String password
) {}