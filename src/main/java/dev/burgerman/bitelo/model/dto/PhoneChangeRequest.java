package dev.burgerman.bitelo.model.dto;

import dev.burgerman.bitelo.model.annotation.PhoneNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(description = "Request DTO for changing password")
public class PhoneChangeRequest {
    @PhoneNumber
    @Schema(description = "New phone number to be set for current authenticated user", example = "+989123456789")
    private final String newPhoneNumber;
}
