
package com.upi.disputeengine.resolution.dto;

import com.upi.disputeengine.resolution.entity.ProposalStatus;

import java.time.LocalDateTime;

public class ResolutionProposalResponse {
    private String resolutionEvidence;
    private String caseReference;
    private String proposedResolution;
    private String policyReferences;
    private ProposalStatus status;
    private String reviewerComments;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public ResolutionProposalResponse() {
    }

    public String getCaseReference() {
        return caseReference;
    }

    public void setCaseReference(String caseReference) {
        this.caseReference = caseReference;
    }

    public String getProposedResolution() {
        return proposedResolution;
    }

    public void setProposedResolution(String proposedResolution) {
        this.proposedResolution = proposedResolution;
    }

    public String getPolicyReferences() {
        return policyReferences;
    }

    public void setPolicyReferences(String policyReferences) {
        this.policyReferences = policyReferences;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    public void setStatus(ProposalStatus status) {
        this.status = status;
    }

    public String getReviewerComments() {
        return reviewerComments;
    }

    public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
    public String getResolutionEvidence() {
    return resolutionEvidence;
}

public void setResolutionEvidence(String resolutionEvidence) {
    this.resolutionEvidence = resolutionEvidence;
}
}
