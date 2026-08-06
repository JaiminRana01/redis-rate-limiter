package com.jaimin.ratelimiter.service;

import java.util.Collections;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import com.jaimin.ratelimiter.model.Client;

@Service
public class RateLimiterService {
    private final StringRedisTemplate redisTemplate;

    private final RedisScript<List<Long>> rateLimitScript;

    @SuppressWarnings("unchecked")
    public RateLimiterService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.rateLimitScript = (RedisScript<List<Long>>) (RedisScript<?>) RedisScript
        .of(new ClassPathResource("scripts/rate_limiter.lua"), List.class);

    }

    public RateLimitResult checkLimit(Client client) {
        String key = "rate_limit:" + client.getApiKey();

        List<Long> result = redisTemplate.execute(
                rateLimitScript,
                Collections.singletonList(key),
                String.valueOf(client.getRateLimit()),
                String.valueOf(client.getRateLimitWindowSeconds()));

        boolean isAllowed = result.get(0) == 1;

        long count = result.get(1);
        long ttl = result.get(2);

        long remaining = Math.max(0, client.getRateLimit() - count);

        long retryAfterSeconds = (ttl > 0) ? ttl : client.getRateLimitWindowSeconds();

        return new RateLimitResult(isAllowed, remaining, retryAfterSeconds);
    }
}
