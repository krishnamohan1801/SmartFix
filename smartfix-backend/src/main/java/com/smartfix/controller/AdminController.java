package com.smartfix.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.HashMap;
import com.smartfix.service.ComplaintService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import com.smartfix.dto.AssignmentResponse;
import java.util.List;

import com.smartfix.dto.UpdateUserStatusRequest;
import com.smartfix.entity.User;
import com.smartfix.service.UserService;

import jakarta.validation.Valid;
import com.smartfix.service.AssignmentService;
import com.smartfix.dto.CreateAdminRequest;
import com.smartfix.dto.ProfileResponse;
import com.smartfix.dto.AdminUserResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminController 
{

    private final ComplaintService complaintService;
    private final UserService userService;
    private final AssignmentService assignmentService;

    public AdminController(
            ComplaintService complaintService,
            UserService userService,
            AssignmentService assignmentService) 
    {

        this.complaintService = complaintService;
        this.userService = userService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/total-complaints")
    public long getTotalComplaints() 
    {
        return complaintService.getTotalComplaints();
    }
    
    @GetMapping("/status/{status}")
    public long getComplaintsCountByStatus(@PathVariable String status) 
    {
        return complaintService.getComplaintsCountByStatus(status);
    }
    
    @GetMapping("/status-counts")
    public Map<String, Long> getAllStatusCounts() 
    {
        return complaintService.getAllStatusCounts();
    }
    
    @GetMapping("/priority-counts")
    public Map<String, Long> getAllPriorityCounts() 
    {
        return complaintService.getAllPriorityCounts();
    }
    
    @GetMapping("/department-counts")
    public Map<String, Long> getAllDepartmentCounts() 
    {
        return complaintService.getAllDepartmentCounts();
    }
    
    @GetMapping("/summary")
    public Map<String, Object> getDashboardSummary() 
    {

        Map<String, Object> summary = new HashMap<>();

        summary.put("totalComplaints", complaintService.getTotalComplaints());
        summary.put("statusCounts", complaintService.getAllStatusCounts());
        summary.put("priorityCounts", complaintService.getAllPriorityCounts());
        summary.put("departmentCounts", complaintService.getAllDepartmentCounts());

        return summary;
    }
    
    @GetMapping("/staff")
    public List<User> getAllStaff() 
    {
        return userService.getAllStaff();
    }
    
    @GetMapping("/users")
    public List<AdminUserResponse> getAllUsers()
    {
        return userService.getAllUsersForAdmin();
    }
    
    @GetMapping("/assignments")
    public List<AssignmentResponse> getAllAssignments() {
        return assignmentService.getAllAssignments();
    }
    
    @PatchMapping("/users/{id}/status")
    public AdminUserResponse updateUserStatus(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateUserStatusRequest request) {

        return userService.updateUserStatusForAdmin(
                id,
                request.getActive()
        );
    }

    
    
}