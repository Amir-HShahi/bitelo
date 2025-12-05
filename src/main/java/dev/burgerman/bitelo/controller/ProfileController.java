package dev.burgerman.bitelo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import dev.burgerman.bitelo.mapper.UserMapper;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.RateLimit;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.dto.ApiDomainResponse;
import dev.burgerman.bitelo.model.dto.ChangeProfileResponse;
import dev.burgerman.bitelo.model.dto.GetProfilePictureResponse;
import dev.burgerman.bitelo.model.dto.GetProfileResponse;
import dev.burgerman.bitelo.model.dto.PhoneChangeRequest;
import dev.burgerman.bitelo.model.dto.UpdateProfileRequest;
import dev.burgerman.bitelo.model.dto.UpdateProfileResponse;
import dev.burgerman.bitelo.model.dto.UsernameChangeRequest;
import dev.burgerman.bitelo.model.dto.UsernameChangeResponse;
import dev.burgerman.bitelo.model.dto.VerifyCodeRequest;
import dev.burgerman.bitelo.services.OtpService;
import dev.burgerman.bitelo.services.PhoneChangeCacheService;
import dev.burgerman.bitelo.services.UserService;
import dev.burgerman.bitelo.services.VerificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/profile")
@Slf4j
@RequiredArgsConstructor
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Profile Management", description = "Endpoints to change and retrieve user profile information")
public class ProfileController {
    private final VerificationService verificationService;
    private final OtpService otpService;
    private final PhoneChangeCacheService cacheService;
    private final UserService userService;

    @PostMapping("/phone-change")
    @RateLimit(maxAttempts = 3, windowMinutes = 60)
    public void initiatePhoneChange(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PhoneChangeRequest request) {
        cacheService.cachePhoneChange(user.getId(), request.getNewPhoneNumber());
        verificationService.initiatePhoneVerification(user);
        log.info("Phone change initiated for user: {}", user.getId());
    }

    @PatchMapping("/phone-change")
    @RateLimit(maxAttempts = 5, windowMinutes = 60)
    public void verifyPhone(@AuthenticationPrincipal User user, @Valid @RequestBody VerifyCodeRequest request) {
        otpService.validateUserOtp(user, request.code());
        String newPhone = cacheService.getPhoneChange(user.getId());
        userService.updatePhoneNumber(user, newPhone);
        cacheService.deletePhoneChange(user.getId());
        log.info("Phone number updated for user: {}", user.getId());
    }

    @PatchMapping("/username")
    @RateLimit(maxAttempts = 3, windowMinutes = 720)
    public UsernameChangeResponse changeUsername(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UsernameChangeRequest request) {
        userService.updateUsername(user, request.newUsername());
        return new UsernameChangeResponse(request.newUsername(), "Username successfully changed");
    }

    @PatchMapping("")
    public UpdateProfileResponse updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest request) {
        UpdateProfileResponse response = userService.updateProfile(user, request);
        response.setMessage("Profile successfully updated");
        return response;
    }

    @GetMapping("")
    public GetProfileResponse getProfile(
            @AuthenticationPrincipal User user) {
        return UserMapper.toGetProfileResponse(user);
    }

    @PostMapping(path = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ChangeProfileResponse uploadProfilePicture(
            @AuthenticationPrincipal User user,
            @RequestParam MultipartFile file) {
        userService.changeProfilePicture(user, file);
        return new ChangeProfileResponse(
                "Profile picture uploaded successfully",
                user.getProfilePictureUrl(),
                user.getProfileThumbnailUrl());
    }

    @GetMapping("/profile-picture")
    public GetProfilePictureResponse getProfilePicture(@AuthenticationPrincipal User user) {
        String profileURL = user.getProfilePictureUrl();
        String thumbnailURL = user.getProfileThumbnailUrl();

        return new GetProfilePictureResponse(
                "Profile picture URL retrieved successfully",
                profileURL,
                thumbnailURL);
    }

    @DeleteMapping("/profile-picture")
    public ApiDomainResponse deleteProfilePicture(@AuthenticationPrincipal User user) {
        userService.setDefaultProfilePicture(user);
        return new ApiDomainResponse("Profile picture deleted successfully", true);
    }
}
