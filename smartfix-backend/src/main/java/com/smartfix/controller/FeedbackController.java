package com.smartfix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.smartfix.dto.CreateFeedbackRequest;
import com.smartfix.dto.FeedbackResponse;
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
    public Object getFeedback(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        Feedback feedback = feedbackService.getFeedbackByComplaintId(id, email);
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        boolean staff = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_STAFF".equals(authority.getAuthority()));
        return admin || staff ? new FeedbackResponse(feedback) : feedback;
    }
}