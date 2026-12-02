
package com.smartfix.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.smartfix.entity.Complaint;
import com.smartfix.service.ComplaintService;
import com.smartfix.dto.CreateComplaintRequest;
import com.smartfix.dto.UpdateComplaintPriorityRequest;
import com.smartfix.dto.PublicComplaintResponse;
import com.smartfix.dto.SimilarComplaintRequest;
import com.smartfix.dto.ComplaintResponse;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController 
{
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) 
    {
        this.complaintService = complaintService;
    }

    @GetMapping("/my-complaints")
    public List<Complaint> getMyComplaints(Authentication authentication)
    {
        String email = authentication.getName();

        return complaintService.getComplaintsByUserEmail(email);
    }

    @GetMapping("/my-status-counts")
    public Map<String, Long> getMyStatusCounts(Authentication authentication) {
        return complaintService.getStatusCountsByUserEmail(authentication.getName());
    }

    @GetMapping("/public")
    public List<PublicComplaintResponse> getPublicComplaints(
            @RequestParam(required = false) Integer departmentId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String search) {
        return complaintService.getPublicComplaints(departmentId, status, location, search);
    }

    @PostMapping("/similar")
    public List<PublicComplaintResponse> findSimilarComplaints(
            @Valid @RequestBody SimilarComplaintRequest request) {
        return complaintService.findSimilarComplaints(request);
    }
    @GetMapping
    public List<ComplaintResponse> getAllComplaints(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Integer departmentId,
            Authentication authentication)
    {
        boolean admin = isAdmin(authentication);
        return complaintService.filterComplaints(status, priority, departmentId).stream()
                .map(complaint -> new ComplaintResponse(complaint, admin))
                .toList();
    }
    
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(
            @Valid @RequestBody CreateComplaintRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Complaint savedComplaint =
                complaintService.createComplaint(request, email);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedComplaint);
    }
    
    @GetMapping("/{id}")
    public Object getComplaintById(
            @PathVariable Integer id,
            Authentication authentication) {

        String email = authentication.getName();

        Complaint complaint = complaintService.getComplaintById(id, email);
        boolean admin = isAdmin(authentication);
        if (admin || isStaff(authentication)) {
            return new ComplaintResponse(complaint, admin);
        }
        return complaint;
    }
    
    @PatchMapping("/{id}/priority")
    public ComplaintResponse updateComplaintPriority(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateComplaintPriorityRequest request)
    {

        return new ComplaintResponse(complaintService.updateComplaintPriority(
                id,
                request.getPriority()
        ), true);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private boolean isStaff(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_STAFF".equals(authority.getAuthority()));
    }
}
