package com.bharatshield.controller;

import com.bharatshield.dto.HumoBotRequest;
import com.bharatshield.dto.HumoBotResponse;
import com.bharatshield.service.PythonFraudClient;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/api/humo-bot", "/humobot"})
@CrossOrigin
public class HumoBotController {
    private final PythonFraudClient pythonFraudClient;

    public HumoBotController(PythonFraudClient pythonFraudClient) {
        this.pythonFraudClient = pythonFraudClient;
    }

    @PostMapping({"/check", "/analyze"})
    public HumoBotResponse check(@Valid @RequestBody HumoBotRequest request) {
        return pythonFraudClient.checkScam(request);
    }
}
