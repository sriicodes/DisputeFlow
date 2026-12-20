
package com.upi.disputeengine.manualreview.dto;

import com.upi.disputeengine.manualreview.entity.ManualReview;
import com.upi.disputeengine.manualreview.entity.ManualReviewStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ManualReviewResponse {

    private String reviewReference;
    private String transactionId;
    private BigDecimal amount;
    private LocalDateTime transactionTime;
    private String complaintText;
    private String issueType;
    private String language;
    private String aiSummary;
    private String reviewReason;
    private boolean transactionFound;
    private boolean amountMatches;
    private ManualReviewStatus status;
    private String reviewerComments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ManualReviewResponse() {
    }

    public static ManualReviewResponse fromEntity(ManualReview review) {
        ManualReviewResponse response = new ManualReviewResponse();

        response.reviewReference = review.getReviewReference();
        response.transactionId = review.getTransactionId();
        response.amount = review.getAmount();
        response.transactionTime = review.getTransactionTime();
        response.complaintText = review.getComplaintText();
        response.issueType = review.getIssueType();
        response.language = review.getLanguage();
        response.aiSummary = review.getAiSummary();
        response.reviewReason = review.getReviewReason();
        response.transactionFound = review.isTransactionFound();
        response.amountMatches = review.isAmountMatches();
        response.status = review.getStatus();
        response.reviewerComments = review.getReviewerComments();
        response.createdAt = review.getCreatedAt();
        response.updatedAt = review.getUpdatedAt();

        return response;
    }

    public String getReviewReference() { return reviewReference; }
    public String getTransactionId() { return transactionId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getTransactionTime() { return transactionTime; }
    public String getComplaintText() { return complaintText; }
    public String getIssueType() { return issueType; }
    public String getLanguage() { return language; }
    public String getAiSummary() { return aiSummary; }
    public String getReviewReason() { return reviewReason; }
    public boolean isTransactionFound() { return transactionFound; }
    public boolean isAmountMatches() { return amountMatches; }
    public ManualReviewStatus getStatus() { return status; }
    public String getReviewerComments() { return reviewerComments; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
