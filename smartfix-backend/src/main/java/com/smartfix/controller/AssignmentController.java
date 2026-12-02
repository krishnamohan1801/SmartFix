package com.smartfix.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.smartfix.dto.AssignComplaintRequest;
import com.smartfix.dto.AssignmentResponse;
import com.smartfix.dto.ComplaintResponse;
import com.smartfix.entity.Assignment;
import com.smartfix.service.AssignmentService;
import java.util.List;
import com.smartfix.entity.Complaint;
import org.springframework.security.core.Authentication;
import java.util.Map;


@RestController
@RequestMapping("/api/assignments")
public class AssignmentController 
{

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) 
    {
        this.assignmentService = assignmentService;
    }
    
    @GetMapping("/assigned-to-me")
    public List<ComplaintResponse> getMyAssignedComplaints(
            Authentication authentication) {

        String email = authentication.getName();

        return assignmentService.getAssignedComplaintsByEmail(email).stream()
                .map(complaint -> new ComplaintResponse(complaint, false))
                .toList();
    }

    @GetMapping("/status-counts")
    public Map<String, Long> getMyStatusCounts(Authentication authentication) {
        return assignmentService.getStatusCountsByEmail(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<AssignmentResponse> assignComplaint(
            @Valid @RequestBody AssignComplaintRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Assignment assignment =
                assignmentService.assignComplaint(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AssignmentResponse.from(assignment));
    }
}