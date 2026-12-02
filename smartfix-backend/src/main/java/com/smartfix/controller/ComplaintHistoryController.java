package com.smartfix.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.smartfix.entity.ComplaintHistory;
import com.smartfix.dto.ComplaintHistoryResponse;
import com.smartfix.service.ComplaintHistoryService;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintHistoryController {

    private final ComplaintHistoryService complaintHistoryService;

    public ComplaintHistoryController(ComplaintHistoryService complaintHistoryService) {
        this.complaintHistoryService = complaintHistoryService;
    }

    @GetMapping("/{id}/history")
    public Object getComplaintHistory(
            @PathVariable Integer id,
            Authentication authentication) {
        boolean admin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        boolean staff = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_STAFF".equals(authority.getAuthority()));
        List<ComplaintHistory> history = complaintHistoryService.getComplaintHistory(
                id,
                authentication.getName());
        if (!admin && !staff) {
            return history;
        }
        return history.stream()
                .map(item -> new ComplaintHistoryResponse(item, admin))
                .toList();
    }
}