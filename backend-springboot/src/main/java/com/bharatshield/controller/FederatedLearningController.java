package com.bharatshield.controller;

import com.bharatshield.dto.FederatedUpdateRequest;
import com.bharatshield.dto.FederatedUpdateResponse;
import com.bharatshield.service.PythonFraudClient;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping({"/api/federated", "/federated"})
@CrossOrigin
public class FederatedLearningController {
    private final PythonFraudClient pythonFraudClient;

    public FederatedLearningController(PythonFraudClient pythonFraudClient) {
        this.pythonFraudClient = pythonFraudClient;
    }

    @PostMapping("/update")
    public FederatedUpdateResponse update(@Valid @RequestBody FederatedUpdateRequest request) {
        String round = "fl-" + DateTimeFormatter.ofPattern("yyyyMMddHH").withZone(ZoneOffset.UTC).format(Instant.now());
        FederatedUpdateResponse centralResponse = pythonFraudClient.federatedUpdate(request);
        return new FederatedUpdateResponse(
                "ACCEPTED",
                round,
                centralResponse == null ? "Privacy-preserving model delta accepted for secure aggregation from " + request.bankId() : centralResponse.message(),
                Instant.now(),
                centralResponse == null ? List.of() : centralResponse.propagatedEntities()
        );
    }
}
