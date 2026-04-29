package com.bharatshield.config;

import com.bharatshield.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiKeyAuthFilterTest {
    private final JwtService jwtService = mock(JwtService.class);
    private final ApiKeyAuthFilter filter = new ApiKeyAuthFilter("bharatshield-demo-key", jwtService);

    @Test
    void rejectsInvalidBearerTokenEvenWhenApiKeyIsPresent() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/dashboard/summary");
        request.addHeader("Authorization", "Bearer expired-token");
        request.addHeader("X-API-Key", "bharatshield-demo-key");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void acceptsApiKeyWhenNoBearerTokenIsSupplied() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/dashboard/summary");
        request.addHeader("X-API-Key", "bharatshield-demo-key");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void acceptsValidBearerToken() throws Exception {
        when(jwtService.isValid("valid-token")).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/dashboard/summary");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(200);
    }
}
