package com.strongroom.bank.ratelimit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.RedisSystemException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;


@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    public RateLimitFilter(RateLimitService rateLimitService, ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        RateLimitPolicy policy = getPolicy(request);
        if (policy == null) {
            filterChain.doFilter(request, response);
            return;
        }
        String incomingIp = request.getRemoteAddr();
        String key = "strongroom:ratelimit:" + policy.keyPrefix() + ":" + incomingIp;
        RateLimitResult result;
        try {
            result = rateLimitService.incrementAndGet(key, policy.windowInSeconds());
        } catch (RedisConnectionFailureException | RedisSystemException ex) {
            RateLimitErrorResponse errorResponse = new RateLimitErrorResponse(503, "Service Unavailable", "The required service is down. Please try later");
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(), errorResponse);
            return;
        }
        if (result.currentCount() > policy.maxRequests()) {
            RateLimitErrorResponse errorResponse = new RateLimitErrorResponse(429, "Too Many Requests", "Too many requests. Please try again later");
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Retry-After", String.valueOf(result.ttlSeconds()));
            objectMapper.writeValue(response.getWriter(), errorResponse);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private RateLimitPolicy getPolicy(HttpServletRequest request) {
        if (request == null) {
            throw new IllegalStateException("Request is required");
        }
        String uri = request.getRequestURI();
        String method = request.getMethod();
        if (uri.equals("/api/auth/v1/login") && method.equals("POST")) {
            return new RateLimitPolicy("login", 5, 60);
        }
        if (uri.equals("/api/auth/v1/refresh") && method.equals("POST")) {
            return new RateLimitPolicy("refresh", 10, 60);
        }
        if (uri.equals("/api/auth/v1/register") && method.equals("POST")) {
            return new RateLimitPolicy("registration", 5, 60);
        }
        if (uri.equals("/api/auth/v1/logout") && method.equals("POST")) {
            return new RateLimitPolicy("logout", 5, 60);
        }
        if (uri.equals("/api/auth/v1/bootstrap") && method.equals("POST")) {
            return new RateLimitPolicy("bootstrap", 5, 60);
        }
        return null;
    }

}
