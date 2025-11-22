package dev.burgerman.bitelo.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class PhoneChangeCacheService {
    private final StringRedisTemplate redisTemplate;

    public void cachePhoneChange(UUID userId, String newPhone) {
        String key = "phone_change:" + userId;
        redisTemplate.opsForValue().set(key, newPhone, 15, TimeUnit.MINUTES);
        log.info("Cached phone change for user: {}", userId);
    }

    public String getPhoneChange(UUID userId) {
        String key = "phone_change:" + userId;
        String phone = redisTemplate.opsForValue().get(key);
        if (phone == null) {
            throw new IllegalStateException("No pending phone change found. Please initiate phone change first.");
        }
        return phone;
    }

    public void deletePhoneChange(UUID userId) {
        String key = "phone_change:" + userId;
        redisTemplate.delete(key);
        log.info("Cleared phone change cache for user: {}", userId);
    }
}