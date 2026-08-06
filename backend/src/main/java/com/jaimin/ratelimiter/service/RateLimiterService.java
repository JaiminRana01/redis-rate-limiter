package com.jaimin.ratelimiter.service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.jaimin.ratelimiter.model.Client;

@Service
public class RateLimiterService {
    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    public RateLimitResult checkLimit(Client client) {
        String key = "rate_limit:"+client.getApiKey();

        Long count = redisTemplate.opsForValue().increment(key);

        if(count != null && count == 1){
            redisTemplate.expire(key, Duration.ofSeconds(client.getRateLimitWindowSeconds()));
        }

        boolean isAllowed = count != null && count <= client.getRateLimit();

        long remaining = Math.max(0, client.getRateLimit() - (count == null?0:count ));

        Long ttl = redisTemplate.getExpire(key,TimeUnit.SECONDS);

        long retryAfterSeconds = (ttl != null && ttl > 0) ? ttl : client.getRateLimitWindowSeconds();

        return new RateLimitResult(isAllowed,remaining,retryAfterSeconds);
    }
}
