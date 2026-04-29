package com.bharatshield.controller;

import com.bharatshield.service.PythonFraudClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/central")
@CrossOrigin
public class CentralRegistryController {
    private final PythonFraudClient pythonFraudClient;

    public CentralRegistryController(PythonFraudClient pythonFraudClient) {
        this.pythonFraudClient = pythonFraudClient;
    }

    @GetMapping("/registry")
    public Map registry() {
        return pythonFraudClient.centralRegistry();
    }
}
