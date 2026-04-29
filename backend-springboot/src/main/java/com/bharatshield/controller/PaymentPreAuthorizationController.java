package com.bharatshield.controller;

import com.bharatshield.dto.TransactionRequest;
import com.bharatshield.dto.TransactionResponse;
import com.bharatshield.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
@CrossOrigin
public class PaymentPreAuthorizationController {
    private final TransactionService transactionService;

    public PaymentPreAuthorizationController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/pre-authorize")
    public TransactionResponse preAuthorize(@Valid @RequestBody TransactionRequest request,
                                            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
                                            @RequestHeader("X-Bank-Id") String bankId) {
        return transactionService.score(request, idempotencyKey, bankId);
    }
}
