package dev.burgerman.bitelo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.RateLimit;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.dto.PhoneChangeRequest;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api/profile/security")
@Slf4j
@RequiredArgsConstructor
@ApiInternalServerErrorResponse
@ApiBearerAuth
@Tag(name = "Profile Secure Management", description = "Endpoints to change sensitive data")
public class ProfileController {
    private final VerificationService verificationService;
    private final OtpService otpService;
    private final PhoneChangeCacheService cacheService;
    private final UserService userService;

    @PostMapping("/phone/request-change")
    @RateLimit(maxAttempts = 3, windowMinutes = 60)
    public void initiatePhoneChange(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PhoneChangeRequest request) {
        cacheService.cachePhoneChange(user.getId(), request.getNewPhoneNumber());
        verificationService.initiatePhoneVerification(user);
        log.info("Phone change initiated for user: {}", user.getId());
    }

    @PostMapping("/phone/verify")
    @RateLimit(maxAttempts = 5, windowMinutes = 60)
    public void verifyPhone(@AuthenticationPrincipal User user, @Valid @RequestBody VerifyCodeRequest request) {
        otpService.validateUserOtp(user, request.code());
        String newPhone = cacheService.getPhoneChange(user.getId());
        userService.updatePhoneNumber(user, newPhone);
        cacheService.deletePhoneChange(user.getId());
        log.info("Phone number updated for user: {}", user.getId());
    }
}
