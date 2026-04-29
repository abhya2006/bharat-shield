package com.bharatshield.dto;

public record BlacklistCheckResponse(
        String app,
        String userId,
        boolean blacklisted,
        Object entry
) {}
