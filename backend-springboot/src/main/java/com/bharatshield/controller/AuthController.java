package com.bharatshield.controller;

import com.bharatshield.dto.AuthRequest;
import com.bharatshield.dto.AuthSessionResponse;
import com.bharatshield.entity.AuthUser;
import com.bharatshield.repository.AuthUserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final AuthUserRepository authUserRepository;
    private final String demoUsername;

    public AuthController(AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository,
                          AuthUserRepository authUserRepository,
                          @Value("${security.demo-username}") String demoUsername) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.authUserRepository = authUserRepository;
        this.demoUsername = demoUsername;
    }

    @PostMapping("/login")
    public AuthSessionResponse login(@Valid @RequestBody AuthRequest request,
                                     HttpServletRequest servletRequest,
                                     jakarta.servlet.http.HttpServletResponse servletResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);

        HttpSession session = servletRequest.getSession(true);
        String subject = normalizeSubject(request.username());
        AuthUser user = authUserRepository.findByEmailIgnoreCase(subject)
                .filter(AuthUser::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        log.info("Authenticated user={} role={} bank={} sessionId={}",
                user.getEmail(), user.getRole(), user.getBankId(), session.getId());

        return new AuthSessionResponse(
                "BharatShield",
                "AUTHENTICATED",
                user.getEmail(),
                user.getRole(),
                user.getAccessScope(),
                user.getBankId(),
                user.getDisplayName(),
                session.getId()
        );
    }

    @GetMapping("/me")
    public AuthSessionResponse me(Authentication authentication, HttpServletRequest servletRequest) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }

        AuthUser user = authUserRepository.findByEmailIgnoreCase(authentication.getName())
                .filter(AuthUser::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session"));
        HttpSession session = servletRequest.getSession(false);

        return new AuthSessionResponse(
                "BharatShield",
                "AUTHENTICATED",
                user.getEmail(),
                user.getRole(),
                user.getAccessScope(),
                user.getBankId(),
                user.getDisplayName(),
                session != null ? session.getId() : null
        );
    }

    private String normalizeSubject(String username) {
        String subject = username.trim().toLowerCase();
        if (subject.equals(demoUsername.trim().toLowerCase())) {
            return "admin@bharatshield.gov.in";
        }
        return subject;
    }
}
