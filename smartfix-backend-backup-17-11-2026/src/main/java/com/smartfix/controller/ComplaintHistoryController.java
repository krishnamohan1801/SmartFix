package com.smartfix.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.smartfix.entity.ComplaintHistory;
import com.smartfix.service.ComplaintHistoryService;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintHistoryController {

    private final ComplaintHistoryService complaintHistoryService;

    public ComplaintHistoryController(ComplaintHistoryService complaintHistoryService) {
        this.complaintHistoryService = complaintHistoryService;
    }

    @GetMapping("/{id}/history")
    public List<ComplaintHistory> getComplaintHistory(
            @PathVariable Integer id,
            Authentication authentication) {
        return complaintHistoryService.getComplaintHistory(
                id,
                authentication.getName()
        );
    }
}