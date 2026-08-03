package com.guardians.infrastructure.ratelimit;

import com.guardians.exception.CustomException;
import com.guardians.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Redis INCR 기반 고정 윈도우 rate limiter.
 * 로그인/플래그 제출처럼 짧은 시간에 반복 요청을 무제한 허용하면 안 되는 엔드포인트에 사용한다.
 */
@Component
@RequiredArgsConstructor
public class RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * key에 대한 요청 횟수를 증가시키고, window 시간 안에 maxRequests를 넘으면 CustomException(TOO_MANY_REQUESTS)을 던진다.
     */
    public void checkOrThrow(String key, int maxRequests, Duration window) {
        String redisKey = "ratelimit:" + key;
        Long count = redisTemplate.opsForValue().increment(redisKey);
        if (count != null && count == 1L) {
            redisTemplate.expire(redisKey, window);
        }
        if (count != null && count > maxRequests) {
            throw new CustomException(ErrorCode.TOO_MANY_REQUESTS);
        }
    }
}
