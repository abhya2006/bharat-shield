package com.bharatshield.dto;

import jakarta.validation.constraints.NotBlank;

public record HumoBotRequest(
        @NotBlank String userId,
        @NotBlank String message,
        String beneficiaryId,
        String upiId,
        String url,
        String callDescription,
        String screenshotBase64
) {}
