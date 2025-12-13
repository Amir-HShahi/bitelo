package dev.burgerman.bitelo.services;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.burgerman.bitelo.model.Otp;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OtpService {
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRATION_MINUTES = 5;
    private static final String OTP_KEY_PREFIX = "otp:";

    private final SecureRandom random = new SecureRandom();
    private final StringRedisTemplate redisTemplate;

    private String generateCode() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    @Transactional
    public Otp createOtp(User user) {
        invalidateExistingOtps(user);

        log.info("Creating new OTP for user: {}", user.getId());
        String code = generateCode();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(OTP_EXPIRATION_MINUTES);

        Otp otp = new Otp();
        otp.setCode(code);
        otp.setCreatedAt(now);
        otp.setExpiresAt(expiresAt);
        otp.setVerified(false);
        otp.setUser(user);

        String key = getRedisKey(user);
        redisTemplate.opsForValue().set(key, code, Duration.ofMinutes(OTP_EXPIRATION_MINUTES));

        return otp;
    }

    @Transactional
    public void validateUserOtp(User user, String code) {
        String userId = user.getId().toString();
        String key = getRedisKey(user);

        log.info("Finding valid OTP for user: {}", userId);
        String storedCode = redisTemplate.opsForValue().get(key);

        if (storedCode == null) {
            log.warn("Provided code of user: {} is invalid or expired", userId);
            throw new BadRequestException("Invalid or expired code", DomainErrorType.INVALID_OTP);
        }

        if (!storedCode.equals(code)) {
            log.warn("Provided code of user: {} is invalid", userId);
            throw new BadRequestException("Invalid code", DomainErrorType.INVALID_OTP);
        }

        log.info("Provided code of user: {} is valid", userId);
        redisTemplate.delete(key);
    }

    private void invalidateExistingOtps(User user) {
        log.info("Invalidating existing OTPs of userId {}", user.getId());
        redisTemplate.delete(getRedisKey(user));
    }

    private String getRedisKey(User user) {
        return OTP_KEY_PREFIX + user.getId().toString();
    }
}
