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
import com.jaimin.ratelimiter.service.RateLimiterService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitFilter extends OncePerRequestFilter{

    private final ClientRepository clientRepository;

    private final RateLimiterService rateLimiterService;

    private final RequestLogRepository requestLogRepository;

    public RateLimitFilter(ClientRepository clientRepository, RateLimiterService rateLimiterService, RequestLogRepository requestLogRepository){
        this.clientRepository = clientRepository;
        this.rateLimiterService = rateLimiterService;
        this.requestLogRepository = requestLogRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        return request.getRequestURI().equals("/api/health");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String apiKey = request.getHeader("X-API-Key");

        if(apiKey == null){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing X-API-KEY header");
            return;
        }

        Optional<Client> clientOpt = clientRepository.findByApiKey(apiKey);

        if (clientOpt.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid API key");
            return;
        }

        Client client = clientOpt.get();

        boolean isAllowed = rateLimiterService.isAllowed(client);

        RequestLog requestLog = new RequestLog();
        requestLog.setClient(client);
        requestLog.setAllowed(isAllowed);
        requestLog.setEndpoint(request.getRequestURI());
        requestLog.setRequestedAt(LocalDateTime.now());

        requestLogRepository.save(requestLog);

        if(!isAllowed){
            response.setStatus(429);
            response.getWriter().write("Rate limit exceeded!");
            return;
        }

        filterChain.doFilter(request, response);
    }
    
}
