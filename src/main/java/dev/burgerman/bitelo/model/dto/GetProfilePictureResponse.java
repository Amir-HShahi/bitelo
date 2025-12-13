package dev.burgerman.bitelo.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response containing URLs for the user's profile picture and its thumbnail")
public record GetProfilePictureResponse(
        @Schema(description = "Response message", example = "Profile picture URL retrieved successfully")
        String message,
        
        @Schema(description = "URL of the user's profile picture", example = "https://res.cloudinary.com/bitelo/profile_pictures/user123.jpg")
        String profilePictureURL,

        @Schema(description = "URL of the user's profile picture thumbnail", example = "https://res.cloudinary.com/bitelo/profile_pictures/thumbnails/user123.jpg")
        String thumbnailURL) {
}