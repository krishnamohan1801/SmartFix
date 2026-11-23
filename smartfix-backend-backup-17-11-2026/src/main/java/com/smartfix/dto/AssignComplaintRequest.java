package com.smartfix.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AssignComplaintRequest {

    @NotNull(message = "Complaint ID is required")
    @Min(value = 1, message = "Complaint ID must be positive")
    private Integer complaintId;

    @NotNull(message = "Staff ID is required")
    @Min(value = 1, message = "Staff ID must be positive")
    private Integer staffId;

    public AssignComplaintRequest() {
    }

    public Integer getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Integer complaintId) {
        this.complaintId = complaintId;
    }

    public Integer getStaffId() {
        return staffId;
    }

    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
    }
}