package com.smartfix.dto;

import java.time.LocalDateTime;

import com.smartfix.entity.ComplaintHistory;

public class ComplaintHistoryResponse {
    private final Integer id;
    private final Integer complaintId;
    private final String oldStatus;
    private final String newStatus;
    private final UserIdentityResponse changedBy;
    private final String remarks;
    private final LocalDateTime changedAt;

    public ComplaintHistoryResponse(ComplaintHistory history, boolean maskStudentIdentity) {
        this.id = history.getId();
        this.complaintId = history.getComplaint() == null ? null : history.getComplaint().getId();
        this.oldStatus = history.getOldStatus();
        this.newStatus = history.getNewStatus();
        this.changedBy = history.getChangedBy() == null
                ? null
                : new UserIdentityResponse(history.getChangedBy(), maskStudentIdentity);
        this.remarks = history.getRemarks();
        this.changedAt = history.getChangedAt();
    }

    public Integer getId() { return id; }
    public Integer getComplaintId() { return complaintId; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public UserIdentityResponse getChangedBy() { return changedBy; }
    public String getRemarks() { return remarks; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
