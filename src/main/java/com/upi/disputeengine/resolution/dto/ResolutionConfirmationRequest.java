package com.upi.disputeengine.resolution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResolutionConfirmationRequest {

    @NotBlank(message = "Resolution evidence is required.")
    @Size(min = 10, max = 2000, message = "Resolution evidence must be between 10 and 2000 characters.")
    private String evidence;

    public ResolutionConfirmationRequest() {
    }

    public String getEvidence() {
        return evidence;
    }

    public void setEvidence(String evidence) {
        this.evidence = evidence;
    }
}
