package dev.burgerman.bitelo.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.swagger.ApiBearerAuth;
import dev.burgerman.bitelo.model.annotation.swagger.ApiInternalServerErrorResponse;
import dev.burgerman.bitelo.model.dto.PhoneChangeRequest;
import dev.burgerman.bitelo.model.dto.VerifyCodeRequest;
import dev.burgerman.bitelo.services.OtpService;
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
public class ProfileSecurityController {
    private final VerificationService verificationService;
    private final OtpService otpService;

    @PostMapping("/phone/initiate")
    public void initiatePhoneChange(@AuthenticationPrincipal User user, @Valid @RequestBody PhoneChangeRequest request) {
        /// temp phone 
        verificationService.initiatePhoneVerification(user);
    }

    @PostMapping("/phone/verify")
    public void verifyPhone(@AuthenticationPrincipal User user, @Valid @RequestBody VerifyCodeRequest request) {
        otpService.validateUserOtp(user, request.code());
        // update phone number
    }
}
