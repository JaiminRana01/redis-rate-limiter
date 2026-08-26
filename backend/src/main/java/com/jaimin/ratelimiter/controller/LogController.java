package com.jaimin.ratelimiter.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jaimin.ratelimiter.dto.RequestLogDto;
import com.jaimin.ratelimiter.repository.RequestLogRepository;


@RestController
public class LogController {

    private final RequestLogRepository requestLogRepository;

    public LogController(RequestLogRepository requestLogRepository) {
        this.requestLogRepository = requestLogRepository;
    }

    @GetMapping("/api/logs")
    public List<RequestLogDto> getRecentLogs() {
        return requestLogRepository.findTop50ByOrderByRequestedAtDesc()
        .stream()
        .map(log -> new RequestLogDto(
            log.getId(), 
            log.getClient().getName(), 
            log.getEndpoint(),
            log.getRequestedAt(),
            log.isAllowed()
        )).toList();
    }
    
}
