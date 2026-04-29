package com.bharatshield.controller;

import com.bharatshield.dto.DecisionApplyRequest;
import com.bharatshield.dto.DecisionApplyResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping({"/api/decision", "/decision"})
@CrossOrigin
public class DecisionController {
    @PostMapping("/apply")
    public DecisionApplyResponse apply(@Valid @RequestBody DecisionApplyRequest request) {
        double signalLift = request.signals() == null ? 0.0 : Math.min(request.signals().size() * 0.03, 0.12);
        double fusedScore = Math.min((request.localRiskScore() * 0.45) + (request.globalRiskScore() * 0.50) + signalLift, 1.0);

        String decision = fusedScore >= 0.72 ? "BLOCK" : fusedScore >= 0.42 ? "CHALLENGE" : "ALLOW";
        String riskLevel = fusedScore >= 0.72 ? "CRITICAL" : fusedScore >= 0.42 ? "MEDIUM" : "LOW";
        List<String> controls = new ArrayList<>();
        if ("BLOCK".equals(decision)) {
            controls.add("freeze_transaction_before_execution");
            controls.add("open_case_for_fraud_ops");
        } else if ("CHALLENGE".equals(decision)) {
            controls.add("step_up_otp");
            controls.add("user_intent_confirmation");
        } else {
            controls.add("continue_monitoring");
        }

        return new DecisionApplyResponse(Math.round(fusedScore * 100.0) / 100.0, decision, riskLevel, controls, Instant.now());
    }
}
