
package com.upi.disputeengine.complaint.dto;

import java.math.BigDecimal;

public class ComplaintResponse {

    private String transactionId;
    private BigDecimal amount;
    private String issueType;
    private String language;
    private String message;

    private boolean transactionFound;
    private boolean amountMatches;

    private String validationMessage;

    private String manualReviewReference;
    private String manualReviewStatus;

    public ComplaintResponse() {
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public String getValidationMessage() {
        return validationMessage;
    }

    public void setValidationMessage(String validationMessage) {
        this.validationMessage = validationMessage;
    }

    public String getManualReviewReference() {
        return manualReviewReference;
    }

    public void setManualReviewReference(String manualReviewReference) {
        this.manualReviewReference = manualReviewReference;
    }

    public String getManualReviewStatus() {
        return manualReviewStatus;
    }

    public void setManualReviewStatus(String manualReviewStatus) {
        this.manualReviewStatus = manualReviewStatus;
    }
}
