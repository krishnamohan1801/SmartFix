package com.smartfix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.smartfix.dto.CreateFeedbackRequest;
import com.smartfix.entity.Feedback;
import com.smartfix.service.FeedbackService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/complaints")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/{id}/feedback")
    @ResponseStatus(HttpStatus.CREATED)
    public Feedback submitFeedback(
            @PathVariable Integer id,
            @Valid @RequestBody CreateFeedbackRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        return feedbackService.submitFeedback(id, request, email);
    }
    
    @GetMapping("/{id}/feedback")
    public Feedback getFeedback(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        return feedbackService.getFeedbackByComplaintId(id, email);
    }
}