package com.bharatshield.controller;

import com.bharatshield.dto.FeedbackRequest;
import com.bharatshield.entity.AnalystFeedback;
import com.bharatshield.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin
public class FeedbackController {
    private final FeedbackService service;

    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    @PostMapping
    public AnalystFeedback save(@Valid @RequestBody FeedbackRequest request) {
        return service.save(request);
    }
}
