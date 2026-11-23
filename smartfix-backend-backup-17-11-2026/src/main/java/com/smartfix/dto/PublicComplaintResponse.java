package com.smartfix.dto;

import java.time.LocalDateTime;

public class PublicComplaintResponse {
    private Integer id;
    private String title;
    private String description;
    private String location;
    private String status;
    private String departmentName;
    private LocalDateTime createdAt;

    public PublicComplaintResponse(
            Integer id,
            String title,
            String description,
            String location,
            String status,
            String departmentName,
            LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.location = location;
        this.status = status;
        this.departmentName = departmentName;
        this.createdAt = createdAt;
    }

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public String getDepartmentName() { return departmentName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
