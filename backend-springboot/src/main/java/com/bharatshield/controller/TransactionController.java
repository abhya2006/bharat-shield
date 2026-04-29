package com.bharatshield.controller;

import com.bharatshield.dto.TransactionRequest;
import com.bharatshield.dto.TransactionResponse;
import com.bharatshield.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/api/transactions", "/transaction"})
@CrossOrigin
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping({"/score", "/process"})
    public TransactionResponse score(@Valid @RequestBody TransactionRequest request,
                                     @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
                                     @RequestHeader(value = "X-Bank-Id", required = false) String bankId) {
        return service.score(request, idempotencyKey, bankId);
    }

    @GetMapping
    public List<TransactionResponse> recent() {
        return service.recent();
    }

    @GetMapping("/{id}")
    public TransactionResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
