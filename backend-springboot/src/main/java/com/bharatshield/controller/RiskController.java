package com.bharatshield.controller;

import com.bharatshield.dto.FraudPredictionResponse;
import com.bharatshield.dto.TransactionRequest;
import com.bharatshield.service.PythonFraudClient;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/risk", "/risk"})
@CrossOrigin
public class RiskController {
    private final PythonFraudClient pythonFraudClient;

    public RiskController(PythonFraudClient pythonFraudClient) {
        this.pythonFraudClient = pythonFraudClient;
    }

    @PostMapping("/evaluate")
    public FraudPredictionResponse evaluate(@Valid @RequestBody TransactionRequest request) {
        return pythonFraudClient.predict(request);
    }
}
