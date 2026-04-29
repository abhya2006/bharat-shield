package com.bharatshield.dto;

import java.time.Instant;
import java.util.List;

public record FederatedUpdateResponse(
        String status,
        String aggregationRound,
        String message,
        Instant acceptedAt,
        List<String> propagatedEntities
) {}
