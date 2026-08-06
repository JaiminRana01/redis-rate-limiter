package com.jaimin.ratelimiter.service;

public record RateLimitResult(boolean allowed, long remaining, long retryAfterSeconds) {
}
