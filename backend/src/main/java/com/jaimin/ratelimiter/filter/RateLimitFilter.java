package com.jaimin.ratelimiter.filter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jaimin.ratelimiter.model.Client;
import com.jaimin.ratelimiter.model.RequestLog;
import com.jaimin.ratelimiter.repository.ClientRepository;
import com.jaimin.ratelimiter.repository.RequestLogRepository;
import com.jaimin.ratelimiter.service.RateLimitResult;
import com.jaimin.ratelimiter.service.RateLimiterService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final ClientRepository clientRepository;

    private final RateLimiterService rateLimiterService;

    private final RequestLogRepository requestLogRepository;

    private final ObjectMapper objectMapper;

    public RateLimitFilter(ClientRepository clientRepository,
            RateLimiterService rateLimiterService,
            RequestLogRepository requestLogRepository,
            ObjectMapper objectMapper) {
        this.clientRepository = clientRepository;
        this.rateLimiterService = rateLimiterService;
        this.requestLogRepository = requestLogRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String uri = request.getRequestURI();
        return uri.equals("/api/health") || uri.equals("/api/logs");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String apiKey = request.getHeader("X-API-Key");

        if (apiKey == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Missing X-API-Key header");
            return;
        }

        Optional<Client> clientOpt = clientRepository.findByApiKey(apiKey);

        if (clientOpt.isEmpty()) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid API key");
            return;
        }

        Client client = clientOpt.get();

        RateLimitResult result = rateLimiterService.checkLimit(client);

        RequestLog requestLog = new RequestLog();
        requestLog.setClient(client);
        requestLog.setAllowed(result.allowed());
        requestLog.setEndpoint(request.getRequestURI());
        requestLog.setRequestedAt(LocalDateTime.now());

        response.setHeader("X-RateLimit-Limit", String.valueOf(client.getRateLimit()));
        response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));

        requestLogRepository.save(requestLog);

        if (!result.allowed()) {
            response.setHeader("Retry-After", String.valueOf(result.retryAfterSeconds()));
            writeError(response, 429, "Rate limit exceeded!");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(new ErrorResponse(message)));
    }

}
