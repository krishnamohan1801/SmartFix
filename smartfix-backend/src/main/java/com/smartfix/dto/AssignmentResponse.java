package com.smartfix.dto;

import java.time.LocalDateTime;

import com.smartfix.entity.Assignment;

public class AssignmentResponse 
{

    private Integer assignmentId;

    private Integer complaintId;
    private String complaintTitle;
    private String complaintStatus;
    private String complaintPriority;

    private Integer staffId;
    private String staffName;

    private String assignedByName;

    private LocalDateTime assignedAt;
    
    public AssignmentResponse(
            Integer assignmentId,
            Integer complaintId,
            String complaintTitle,
            String complaintStatus,
            String complaintPriority,
            Integer staffId,
            String staffName,
            String assignedByName,
            LocalDateTime assignedAt) 
    {

        this.assignmentId = assignmentId;
        this.complaintId = complaintId;
        this.complaintTitle = complaintTitle;
        this.complaintStatus = complaintStatus;
        this.complaintPriority = complaintPriority;
        this.staffId = staffId;
        this.staffName = staffName;
        this.assignedByName = assignedByName;
        this.assignedAt = assignedAt;
    }

    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getComplaint().getId(),
                assignment.getComplaint().getTitle(),
                assignment.getComplaint().getStatus(),
                assignment.getComplaint().getPriority(),
                assignment.getStaff().getId(),
                assignment.getStaff().getName(),
                assignment.getAssignedBy().getName(),
                assignment.getAssignedAt());
    }

	public Integer getAssignmentId() {
		return assignmentId;
	}

	public void setAssignmentId(Integer assignmentId) {
		this.assignmentId = assignmentId;
	}

	public Integer getComplaintId() {
		return complaintId;
	}

	public void setComplaintId(Integer complaintId) {
		this.complaintId = complaintId;
	}

	public String getComplaintTitle() {
		return complaintTitle;
	}

	public void setComplaintTitle(String complaintTitle) {
		this.complaintTitle = complaintTitle;
	}

	public String getComplaintStatus() {
		return complaintStatus;
	}

	public void setComplaintStatus(String complaintStatus) {
		this.complaintStatus = complaintStatus;
	}

	public String getComplaintPriority() {
		return complaintPriority;
	}

	public void setComplaintPriority(String complaintPriority) {
		this.complaintPriority = complaintPriority;
	}

	public Integer getStaffId() {
		return staffId;
	}

	public void setStaffId(Integer staffId) {
		this.staffId = staffId;
	}

	public String getStaffName() {
		return staffName;
	}

	public void setStaffName(String staffName) {
		this.staffName = staffName;
	}

	public String getAssignedByName() {
		return assignedByName;
	}

	public void setAssignedByName(String assignedByName) {
		this.assignedByName = assignedByName;
	}

	public LocalDateTime getAssignedAt() {
		return assignedAt;
	}

	public void setAssignedAt(LocalDateTime assignedAt) {
		this.assignedAt = assignedAt;
	}
}