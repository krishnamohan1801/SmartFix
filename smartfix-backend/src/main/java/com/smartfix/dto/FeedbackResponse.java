package com.smartfix.dto;

import java.time.LocalDateTime;

import com.smartfix.entity.Feedback;

public class FeedbackResponse {
    private final Integer id;
    private final Integer complaintId;
    private final Integer rating;
    private final String comment;
    private final Boolean satisfied;
    private final LocalDateTime createdAt;

    public FeedbackResponse(Feedback feedback) {
        this.id = feedback.getId();
        this.complaintId = feedback.getComplaint() == null
                ? null
                : feedback.getComplaint().getId();
        this.rating = feedback.getRating();
        this.comment = feedback.getComment();
        this.satisfied = feedback.getSatisfied();
        this.createdAt = feedback.getCreatedAt();
    }

    public Integer getId() { return id; }
    public Integer getComplaintId() { return complaintId; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
    public Boolean getSatisfied() { return satisfied; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
