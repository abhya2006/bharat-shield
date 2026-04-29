package com.bharatshield.controller;

import com.bharatshield.dto.DashboardSummaryResponse;
import com.bharatshield.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public DashboardSummaryResponse summary(@RequestHeader(value = "X-Bank-Id", required = false) String bankId) {
        return service.summary(bankId);
    }
}
