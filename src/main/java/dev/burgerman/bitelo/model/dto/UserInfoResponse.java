package dev.burgerman.bitelo.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInfoResponse {
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private String profileThumbnailUrl;
}
