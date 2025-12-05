package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing user profile information")
public record GetProfileResponse(
        @Schema(description = "Response message", example = "Profile retrieved successfully")
        String message,
        @Schema(description = "User ID", example = "123e4567-e89b-12d3-a456-426614174000")
        String id,
        @Schema(description = "Username", example = "john_doe")
        String username,
        @Schema(description = "Phone number E164 format", example = "+1234567890")
        String phoneNumber,
        @Schema(description = "First name", example = "John")
        String firstName,
        @Schema(description = "Last name", example = "Doe")
        String lastName,
        @Schema(description = "Profile picture URL", example = "https://example.com/images/john_doe.jpg")
        String profilePicture,
        @Schema(description = "Profile thumbnail URL", example = "https://example.com/images/john_doe_thumbnail.jpg")
        String profileThumbnail) {
}
