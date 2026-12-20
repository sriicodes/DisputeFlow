
package com.upi.disputeengine.resolution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReviewRequest {

    @NotBlank(message = "Reviewer comments cannot be empty")
    @Size(max = 1000, message = "Comments cannot exceed 1000 characters")
    private String comments;

    public ReviewRequest() {
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
