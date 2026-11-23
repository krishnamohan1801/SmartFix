package com.smartfix.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartfix.dto.UpdateComplaintStatusRequest;
import com.smartfix.entity.Complaint;
import com.smartfix.service.ComplaintStatusService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintStatusController 
{

    private final ComplaintStatusService complaintStatusService;

    public ComplaintStatusController(
            ComplaintStatusService complaintStatusService) 
    {
        this.complaintStatusService = complaintStatusService;
    }

    @PatchMapping("/{id}/status")
    public Complaint updateComplaintStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateComplaintStatusRequest request,
            Authentication authentication) 
    {

        String email = authentication.getName();

        return complaintStatusService.updateStatus(
                id,
                request,
                email
        );
    }
    
    @PatchMapping("/{id}/close")
    public Complaint closeComplaint(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        return complaintStatusService.closeComplaint(id, email);
    }
    
    @PatchMapping("/{id}/reopen")
    public Complaint reopenComplaint(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        return complaintStatusService.reopenComplaint(id, email);
    }
}