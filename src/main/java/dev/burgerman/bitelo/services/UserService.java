package dev.burgerman.bitelo.services;

import java.io.IOException;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import dev.burgerman.bitelo.listener.events.UserCreationEvent;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.dto.LoginRequest;
import dev.burgerman.bitelo.model.dto.RegistrationRequest;
import dev.burgerman.bitelo.model.dto.UpdateProfileRequest;
import dev.burgerman.bitelo.model.dto.UpdateProfileResponse;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.BadRequestException;
import dev.burgerman.bitelo.model.exception.DomainException;
import dev.burgerman.bitelo.model.exception.InvalidCredentialsException;
import dev.burgerman.bitelo.model.exception.UnverifiedUserException;
import dev.burgerman.bitelo.model.exception.UserAlreadyExistsException;
import dev.burgerman.bitelo.repository.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    @Value("${app.security.bcrypt.strength}")
    private int bcryptStrength;

    private final UserRepo userRepo;
    private final Google2FAService google2faService;
    private final AccessTokenBlackListService blackListService;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final CloudinaryService cloudinaryService;
    public final ApplicationEventPublisher eventPublisher;

    @Transactional
    public User registerUser(RegistrationRequest request) {
        ensureUserNotExists(request);
        log.info("Registering user with provided request");
        User user = new User();
        user.setUsername(request.username());
        user.setPhoneNumber(request.phoneNumber());
        user.setPasswordHash(getEncoder().encode(request.password()));
        String secret = google2faService.generateSecretKey(user);
        user.setGoogle2FASecretCode(secret);
        user = userRepo.save(user);
        eventPublisher.publishEvent(new UserCreationEvent(user));
        return user;
    }

    public User loginUser(LoginRequest request) {
        log.info("Finding user with provided phone to login");
        User user = userRepo.findByPhoneNumberOrUsername(request.identifier())
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Invalid credentials",
                        DomainErrorType.INVALID_CREDENTIALS));

        if (!getEncoder().matches(request.password(), user.getPasswordHash())) {
            log.warn("Provided password didn't match to linked user phone number");
            throw new InvalidCredentialsException("Invalid credentials", DomainErrorType.INVALID_CREDENTIALS);
        }

        if (!user.isVerified()) {
            log.warn("User {} login was successful but user has not been verified", user.getId());
            throw new UnverifiedUserException("Please verify your account first", DomainErrorType.UNVERIFIED_USER);
        }

        return user;
    }

    public void logoutUser(User user, String accessToken, String refreshToken) {
        log.info("Logging out user {}", user.getId());
        long expirationSeconds = jwtTokenService.getExpirationDurationInSeconds(accessToken);
        // refresh token revocation
        refreshTokenService.revoke(refreshToken);
        // access token blacklisting
        blackListService.blacklistToken(accessToken, expirationSeconds);
    }

    private void ensureUserNotExists(RegistrationRequest request) {
        log.info("Checking if user with phone exists");
        if (userRepo.existsByPhoneNumber(request.phoneNumber())) {
            log.warn("User with provided phone already exists!");
            throw new UserAlreadyExistsException(
                    "An account with this phone number already exists. Try logging in instead.",
                    DomainErrorType.USER_ALREADY_EXISTS);
        }
    }

    private BCryptPasswordEncoder getEncoder() {
        return new BCryptPasswordEncoder(bcryptStrength);
    }

    public void updatePhoneNumber(User user, String newPhone) {
        user.setPhoneNumber(newPhone);
        userRepo.save(user);
    }

    public void updateUsername(User user, String newUsername) {
        user.setUsername(newUsername);
        userRepo.save(user);
    }

    public UpdateProfileResponse updateProfile(User user, UpdateProfileRequest request) {
        UpdateProfileResponse response = new UpdateProfileResponse();

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
            response.setFirstName(user.getFirstName());
        }

        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
            response.setLastName(user.getLastName());
        }
        user = userRepo.save(user);
        return response;
    }

    public void changeProfilePicture(User user, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty", DomainErrorType.FILE_PROCESSING_ERROR);
        }
        cloudinaryService.deleteProfileWithThumbnail(user.getProfilePictureUrl(), user.getProfileThumbnailUrl());
        try {
            byte[] fileBytes = file.getBytes();
            String contentType = file.getContentType();
            Map<String, String> urls = cloudinaryService.uploadProfileWithThumbnail(fileBytes, contentType,
                    user.getId());
            user.setProfilePictureUrl(urls.get("profilePictureUrl"));
            user.setProfileThumbnailUrl(urls.get("thumbnailUrl"));
            userRepo.save(user);
        } catch (IOException e) {
            log.error("Error reading file bytes: {}", e.getMessage());
            throw new DomainException("Failed to read file bytes", DomainErrorType.FILE_PROCESSING_ERROR);
        }
    }

    public void setDefaultProfilePicture(User user) {
        cloudinaryService.deleteProfileWithThumbnail(user.getProfilePictureUrl(), user.getProfileThumbnailUrl());
        user.setProfilePictureUrl(null);
        user.setProfileThumbnailUrl(null);
        userRepo.save(user);
    }
}
