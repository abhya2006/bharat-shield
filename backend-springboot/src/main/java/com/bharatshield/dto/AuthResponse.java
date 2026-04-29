package com.bharatshield.dto;

import java.time.Instant;

public record AuthResponse(
        String tokenType,
        String accessToken,
        Instant expiresAt,
        String role,
        String accessScope,
        String bankId,
        String displayName
) {}
