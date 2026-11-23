
package com.smartfix.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateComplaintStatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(
        regexp = "IN_PROGRESS|RESOLVED",
        message = "Status must be IN_PROGRESS or RESOLVED"
    )
    private String status;
    private String remarks;

    public UpdateComplaintStatusRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
