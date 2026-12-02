package com.smartfix.dto;

import java.time.LocalDateTime;

import com.smartfix.entity.Complaint;

public class ComplaintResponse {
    private final Integer id;
    private final String title;
    private final String description;
    private final String location;
    private final String priority;
    private final String status;
    private final UserIdentityResponse createdBy;
    private final DepartmentResponse department;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime resolvedAt;

    public ComplaintResponse(Complaint complaint, boolean maskStudentIdentity) {
        this.id = complaint.getId();
        this.title = complaint.getTitle();
        this.description = complaint.getDescription();
        this.location = complaint.getLocation();
        this.priority = complaint.getPriority();
        this.status = complaint.getStatus();
        this.createdBy = complaint.getCreatedBy() == null
                ? null
                : new UserIdentityResponse(complaint.getCreatedBy(), maskStudentIdentity);
        this.department = complaint.getDepartment() == null
                ? null
                : new DepartmentResponse(complaint.getDepartment());
        this.createdAt = complaint.getCreatedAt();
        this.updatedAt = complaint.getUpdatedAt();
        this.resolvedAt = complaint.getResolvedAt();
    }

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public UserIdentityResponse getCreatedBy() { return createdBy; }
    public DepartmentResponse getDepartment() { return department; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
}
