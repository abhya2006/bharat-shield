package com.bharatshield.dto;

import java.util.List;

public record HumoBotResponse(
        double scamScore,
        String decision,
        List<String> warnings,
        String recommendedAction
) {}
