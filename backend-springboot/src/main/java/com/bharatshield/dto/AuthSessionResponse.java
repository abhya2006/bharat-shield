package com.bharatshield.dto;

public record AuthSessionResponse(
        String app,
        String status,
        String username,
        String role,
        String accessScope,
        String bankId,
        String displayName,
        String sessionId
) {}
