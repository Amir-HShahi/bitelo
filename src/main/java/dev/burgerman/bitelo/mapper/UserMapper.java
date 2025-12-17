package dev.burgerman.bitelo.mapper;

import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.dto.GetProfileResponse;

public abstract class UserMapper {
    public static GetProfileResponse toGetProfileResponse(User user) {
        return new GetProfileResponse(
                user.getId().toString(),
                user.getUsername(),
                user.getPhoneNumber(),
                user.getFirstName(),
                user.getLastName(),
                "Profile fetched successfully",
                user.getProfilePictureUrl(),
                user.getProfileThumbnailUrl());
    }
}
