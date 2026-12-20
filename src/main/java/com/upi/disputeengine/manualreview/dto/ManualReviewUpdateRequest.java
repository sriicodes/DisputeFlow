package com.upi.disputeengine.manualreview.dto;

import com.upi.disputeengine.manualreview.entity.ManualReviewStatus;
import jakarta.validation.constraints.Size;

public class ManualReviewUpdateRequest {

    // Optional so a reviewer can save comments without changing the status.
    private ManualReviewStatus status;

    @Size(max = 2000, message = "Comments cannot exceed 2000 characters.")
    private String reviewerComments;

    public ManualReviewUpdateRequest() {
    }

    public ManualReviewStatus getStatus() {
        return status;
    }

    public void setStatus(ManualReviewStatus status) {
        this.status = status;
    }

    public String getReviewerComments() {
        return reviewerComments;
    }

    public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }
}
