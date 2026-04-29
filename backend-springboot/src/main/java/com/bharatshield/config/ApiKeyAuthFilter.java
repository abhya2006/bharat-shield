package com.bharatshield.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.bharatshield.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

public class ApiKeyAuthFilter extends OncePerRequestFilter {
    private static final Set<String> PUBLIC_PATHS = Set.of("/api/health", "/actuator/health", "/auth/login");
    private final String apiKey;
    private final JwtService jwtService;

    public ApiKeyAuthFilter(@Value("${security.api-key}") String apiKey, JwtService jwtService) {
        this.apiKey = apiKey;
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (HttpMethod.OPTIONS.matches(request.getMethod()) || PUBLIC_PATHS.contains(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization != null && !authorization.isBlank()) {
            if (authorization.startsWith("Bearer ")
                    && jwtService.isValid(authorization.substring("Bearer ".length()))) {
                filterChain.doFilter(request, response);
                return;
            }
            unauthorized(response);
            return;
        }

        String suppliedKey = request.getHeader("X-API-Key");
        if (apiKey.equals(suppliedKey)) {
            filterChain.doFilter(request, response);
            return;
        }

        unauthorized(response);
    }

    private void unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"UNAUTHORIZED\",\"message\":\"Missing or invalid JWT/API key\"}");
    }
}
