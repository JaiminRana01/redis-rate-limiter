package com.jaimin.ratelimiter.dto;

import java.time.LocalDateTime;

public record RequestLogDto(
        Long id,
        String clientName,
        String endpoint,
        LocalDateTime requestedAt,
        boolean allowed
) {
}