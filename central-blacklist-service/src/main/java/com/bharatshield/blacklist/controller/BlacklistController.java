package com.bharatshield.blacklist.controller;

import com.bharatshield.blacklist.dto.BlacklistAddRequest;
import com.bharatshield.blacklist.dto.BlacklistCheckResponse;
import com.bharatshield.blacklist.entity.BlacklistEntry;
import com.bharatshield.blacklist.service.BlacklistService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/blacklist")
public class BlacklistController {
    private final BlacklistService blacklistService;

    public BlacklistController(BlacklistService blacklistService) {
        this.blacklistService = blacklistService;
    }

    @PostMapping("/add")
    public BlacklistEntry add(@Valid @RequestBody BlacklistAddRequest request) {
        return blacklistService.add(request.userId(), request.reason(), request.source());
    }

    @GetMapping("/check/{userId}")
    public BlacklistCheckResponse check(@PathVariable String userId) {
        return blacklistService.check(userId);
    }
}
