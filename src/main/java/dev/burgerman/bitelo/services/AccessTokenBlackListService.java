package dev.burgerman.bitelo.services;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccessTokenBlackListService {
    private static final String REDIS_KEY_PREFIX = "blacklisted_token:";

    private final StringRedisTemplate redisTemplate;

    public void blacklistToken(String accessToken, long expirationSeconds) {
        String key = getRedisKey(accessToken);
        redisTemplate.opsForValue().set(key, "blacklisted", expirationSeconds);
        log.info("Blacklisted access token: {}", accessToken);
    }

    private String getRedisKey(String accessToken) {
        return REDIS_KEY_PREFIX + accessToken;
    }

    public boolean isTokenBlacklisted(String accessToken) {
        String key = getRedisKey(accessToken);
        Boolean exists = redisTemplate.hasKey(key);
        boolean blacklisted = exists != null && exists;
        if (blacklisted) {
            log.info("Access token is blacklisted: {}", accessToken);
        }
        return blacklisted;
    }
}
