package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Request to update user profile information")
public class UpdateProfileRequest {
    @Schema(description = "User's new first name", example = "John")
    private String firstName;

    @Schema(description = "User's new last name", example = "Doe")
    private String lastName;
}
