package com.aadhaarkyc.application.service.impl;
import com.aadhaarkyc.application.service.RateLimiterService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisRateLimiterServiceImpl implements RateLimiterService {

    // private final RedisTemplate<String, String> redisTemplate;
@Autowired(required = false)
private RedisTemplate<String, String> redisTemplate;

    @Override
    public boolean isAllowed(String key, int limit, int durationSeconds) {
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            redisTemplate.expire(key, durationSeconds, TimeUnit.SECONDS);
        }

        return count <= limit;
    }
}
