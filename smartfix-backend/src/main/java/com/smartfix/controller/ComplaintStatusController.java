package com.smartfix.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.smartfix.dto.UpdateComplaintStatusRequest;
import com.smartfix.entity.Complaint;
import com.smartfix.dto.ComplaintResponse;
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
    public ComplaintResponse updateComplaintStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateComplaintStatusRequest request,
            Authentication authentication) 
    {

        String email = authentication.getName();

        return new ComplaintResponse(complaintStatusService.updateStatus(
                id,
                request,
                email
        ), false);
    }
    
    @PatchMapping("/{id}/close")
    public ComplaintResponse closeComplaint(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        return new ComplaintResponse(complaintStatusService.closeComplaint(id, email), true);
    }
    
    @PatchMapping("/{id}/reopen")
    public ComplaintResponse reopenComplaint(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        return new ComplaintResponse(complaintStatusService.reopenComplaint(id, email), true);
    }
}