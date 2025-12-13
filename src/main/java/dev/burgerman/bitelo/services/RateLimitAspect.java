package dev.burgerman.bitelo.services;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import dev.burgerman.bitelo.model.User;
import dev.burgerman.bitelo.model.annotation.RateLimit;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.util.concurrent.TimeUnit;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class RateLimitAspect {
    private final StringRedisTemplate redisTemplate;

    @Before("@annotation(rateLimit)")
    public void checkRateLimit(JoinPoint joinPoint, RateLimit rateLimit) {
        User user = extractUser(joinPoint);
        String endpoint = joinPoint.getSignature().getName();

        String key = "ratelimit:" + user.getId() + ":" + endpoint;

        Long attempts = redisTemplate.opsForValue().increment(key);
        long attemptsValue = attempts != null ? attempts : 0L;

        if (attemptsValue == 1) {
            redisTemplate.expire(key, rateLimit.windowMinutes(), TimeUnit.MINUTES);
        }

        if (attemptsValue > rateLimit.maxAttempts()) {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            log.warn("Rate limit exceeded for user: {} on endpoint: {} (TTL: {}s)",
                    user.getId(), endpoint, ttl);
            throw new RateLimitExceededException(
                    "Too many attempts. Try again in " + ttl + " seconds.",
                    DomainErrorType.RATE_LIMIT_EXCEEDED);
        }
    }

    private User extractUser(JoinPoint joinPoint) {
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof User) {
                return (User) arg;
            }
        }
        throw new IllegalStateException("User not found in method arguments");
    }
}