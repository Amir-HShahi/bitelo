package dev.burgerman.bitelo.model.dto;

import dev.burgerman.bitelo.model.annotation.Password;
import dev.burgerman.bitelo.model.annotation.PhoneNumber;
import dev.burgerman.bitelo.model.annotation.Username;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request DTO for registering a new user with phone number and password.")
public record RegistrationRequest(
                @Username
                @Schema(description = "Username for the new user account.", example = "john_doe")
                String username,

                @PhoneNumber
                @Schema(description = "Phone number for the new user account.", example = "+989123456789")
                String phoneNumber,

                @Password
                @Schema(description = "Password for the new user account.", example = "P@ssw0rd123")
                String password
            ) {
}
