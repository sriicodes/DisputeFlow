
package com.upi.disputeengine.resolution.entity;

import com.upi.disputeengine.dispute.entity.DisputeCase;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resolution_proposals")
public class ResolutionProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispute_case_id", nullable = false, unique = true)
    private DisputeCase disputeCase;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String proposedResolution;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String policyReferences;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProposalStatus status;

    private String reviewerComments;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    @Column(length = 2000)
    private String resolutionEvidence;

    public ResolutionProposal() {}

    public Long getId() { return id; }

    public DisputeCase getDisputeCase() { return disputeCase; }
    public void setDisputeCase(DisputeCase disputeCase) {
        this.disputeCase = disputeCase;
    }

    public String getProposedResolution() { return proposedResolution; }
    public void setProposedResolution(String proposedResolution) {
        this.proposedResolution = proposedResolution;
    }

    public String getPolicyReferences() { return policyReferences; }
    public void setPolicyReferences(String policyReferences) {
        this.policyReferences = policyReferences;
    }

    public ProposalStatus getStatus() { return status; }
    public void setStatus(ProposalStatus status) {
        this.status = status;
    }

    public String getReviewerComments() { return reviewerComments; }
    public void setReviewerComments(String reviewerComments) {
        this.reviewerComments = reviewerComments;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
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
