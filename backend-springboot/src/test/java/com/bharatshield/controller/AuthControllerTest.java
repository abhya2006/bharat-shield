package com.bharatshield.controller;

import com.bharatshield.dto.AuthRequest;
import com.bharatshield.dto.AuthSessionResponse;
import com.bharatshield.entity.AuthUser;
import com.bharatshield.repository.AuthUserRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {
    private final AuthUserRepository repository = mock(AuthUserRepository.class);
    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final AuthController controller = new AuthController(
            authenticationManager,
            new HttpSessionSecurityContextRepository(),
            repository,
            "admin");

    @Test
    void acceptsDocumentedAdminAliasForDemoLogin() {
        AuthUser user = new AuthUser();
        user.setEmail("admin@bharatshield.gov.in");
        user.setPasswordHash("encoded-password");
        user.setDisplayName("Platform Admin");
        user.setRole("PLATFORM_ADMIN");
        user.setAccessScope("MAIN_MODEL");
        user.setBankId("BHARATSHIELD");

        when(authenticationManager.authenticate(new UsernamePasswordAuthenticationToken("admin", "Bharat@123")))
                .thenReturn(UsernamePasswordAuthenticationToken.authenticated(
                        "admin@bharatshield.gov.in",
                        null,
                        java.util.List.of()));
        when(repository.findByEmailIgnoreCase("admin@bharatshield.gov.in")).thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse servletResponse = new MockHttpServletResponse();
        AuthSessionResponse response = controller.login(new AuthRequest("admin", "Bharat@123"), request, servletResponse);
        HttpSession session = request.getSession(false);

        assertThat(response.app()).isEqualTo("BharatShield");
        assertThat(response.status()).isEqualTo("AUTHENTICATED");
        assertThat(response.displayName()).isEqualTo("Platform Admin");
        assertThat(response.bankId()).isEqualTo("BHARATSHIELD");
        assertThat(response.sessionId()).isEqualTo(session.getId());
    }
}
