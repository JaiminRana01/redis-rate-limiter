package com.jaimin.ratelimiter.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.jaimin.ratelimiter.model.Client;

@Service
public class RateLimiterService {
    private final StringRedisTemplate redisTemplate;

    public RateLimiterService(StringRedisTemplate redisTemplate){
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(Client client){
        String key = "rate_limit:"+client.getApiKey();

        Long count = redisTemplate.opsForValue().increment(key);

        if(count != null && count == 1) {
            redisTemplate.expire(key, Duration.ofSeconds(client.getRateLimitWindowSeconds()));
        }

        return count != null && count <= client.getRateLimit();
    }
}
