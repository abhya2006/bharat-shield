package com.bharatshield.blacklist.dto;

import jakarta.validation.constraints.NotBlank;

public record BlacklistAddRequest(
        @NotBlank String userId,
        String reason,
        String source
) {}
