
package com.upi.disputeengine.manualreview.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "manual_reviews")
public class ManualReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reviewReference;

    @Column(nullable = false)
    private String transactionId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime transactionTime;

    @Column(nullable = false, length = 2000)
    private String complaintText;

    @Column(nullable = false)
    private String issueType;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false, length = 2000)
    private String aiSummary;

    @Column(nullable = false, length = 1000)
    private String reviewReason;

    @Column(nullable = false)
    private boolean transactionFound;

    @Column(nullable = false)
    private boolean amountMatches;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ManualReviewStatus status;

    @Column(length = 2000)
    private String reviewerComments;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public ManualReview() {
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) {
            status = ManualReviewStatus.PENDING_REVIEW;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getReviewReference() {
        return reviewReference;
    }

    public void setReviewReference(String reviewReference) {
        this.reviewReference = reviewReference;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(LocalDateTime transactionTime) {
        this.transactionTime = transactionTime;
    }

    public String getComplaintText() {
        return complaintText;
    }

    public void setComplaintText(String complaintText) {
        this.complaintText = complaintText;
    }

    public String getIssueType() {
        return issueType;
    }

    public void setIssueType(String issueType) {
        this.issueType = issueType;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getAiSummary() {
        return aiSummary;
    }

    public void setAiSummary(String aiSummary) {
        this.aiSummary = aiSummary;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }

    public boolean isTransactionFound() {
        return transactionFound;
    }

    public void setTransactionFound(boolean transactionFound) {
        this.transactionFound = transactionFound;
    }

    public boolean isAmountMatches() {
        return amountMatches;
    }

    public void setAmountMatches(boolean amountMatches) {
        this.amountMatches = amountMatches;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
