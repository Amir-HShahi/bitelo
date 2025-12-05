package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter
@Schema(description = "Update Profile Response DTO")
public class UpdateProfileResponse {
    @Schema(description = "Response message", example = "Profile updated successfully")
    private String message;

    @Schema(description = "User's new first name", example = "John")
    private String firstName;

    @Schema(description = "User's new last name", example = "Doe")
    private String lastName;
}
