package com.upi.disputeengine.manualreview.service;

import com.upi.disputeengine.complaint.dto.ComplaintRequest;
import com.upi.disputeengine.complaint.dto.ComplaintResponse;
import com.upi.disputeengine.manualreview.dto.ManualReviewResponse;
import com.upi.disputeengine.manualreview.dto.ManualReviewUpdateRequest;
import com.upi.disputeengine.manualreview.entity.ManualReview;
import com.upi.disputeengine.manualreview.entity.ManualReviewStatus;
import com.upi.disputeengine.manualreview.repository.ManualReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ManualReviewService {

    private final ManualReviewRepository manualReviewRepository;

    public ManualReviewService(ManualReviewRepository manualReviewRepository) {
        this.manualReviewRepository = manualReviewRepository;
    }

    @Transactional
    public ManualReviewResponse createReview(
            ComplaintRequest request,
            ComplaintResponse aiResponse,
            String reason) {

        String transactionId = request.getTransactionId().trim();
        String complaintText = request.getComplaintText().trim();

        // Idempotency guard for an exact repeat submission.
        var existing = manualReviewRepository
                .findFirstByTransactionIdAndAmountAndTransactionTimeAndComplaintTextOrderByCreatedAtDesc(
                        transactionId,
                        request.getAmount(),
                        request.getTransactionTime(),
                        complaintText);

        if (existing.isPresent()) {
            return ManualReviewResponse.fromEntity(existing.get());
        }

        ManualReview review = new ManualReview();
        review.setReviewReference("MR-" + UUID.randomUUID()
                .toString().replace("-", "").substring(0, 8).toUpperCase());
        review.setTransactionId(transactionId);
        review.setAmount(request.getAmount());
        review.setTransactionTime(request.getTransactionTime());
        review.setComplaintText(complaintText);
        review.setIssueType(aiResponse.getIssueType());
        review.setLanguage(aiResponse.getLanguage());
        review.setAiSummary(aiResponse.getMessage());
        review.setReviewReason(reason);
        review.setTransactionFound(aiResponse.isTransactionFound());
        review.setAmountMatches(aiResponse.isAmountMatches());
        review.setStatus(ManualReviewStatus.PENDING_REVIEW);

        return ManualReviewResponse.fromEntity(manualReviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ManualReviewResponse> getAllReviews() {
        return manualReviewRepository.findAll().stream()
                .map(ManualReviewResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ManualReviewResponse getReview(String reference) {
        return ManualReviewResponse.fromEntity(findReview(reference));
    }

    @Transactional
    public ManualReviewResponse updateReview(
            String reference,
            ManualReviewUpdateRequest request) {

        ManualReview review = findReview(reference);
        ManualReviewStatus current = review.getStatus();
        ManualReviewStatus next = request.getStatus() == null
                ? current : request.getStatus();

        // A same-status update is valid: officers may edit comments without
        // having to invent a status transition.
        if (current == ManualReviewStatus.VERIFIED
                || current == ManualReviewStatus.REJECTED) {
            if (next != current) {
                throw new IllegalStateException("This manual review is already closed.");
            }
            throw new IllegalStateException(
                    "This manual review is closed; its comments cannot be edited.");
        }

        if (next != current && !isAllowedTransition(current, next)) {
            throw new IllegalStateException(
                    "Invalid manual review status transition from " + current + " to " + next + ".");
        }

        String comments = request.getReviewerComments();
        if (comments != null) {
            comments = comments.trim();
            if (comments.length() > 2000) {
                throw new IllegalArgumentException("Comments cannot exceed 2000 characters.");
            }
        }

        if ((next == ManualReviewStatus.VERIFIED || next == ManualReviewStatus.REJECTED)
                && (comments == null || comments.isBlank())) {
            throw new IllegalArgumentException(
                    "Reviewer comments are required when closing a manual review.");
        }

        // Unknown transaction or amount mismatch cannot be marked verified
        // from the submitted data alone. It must first be reconciled with
        // authoritative simulated records (or stay in NEEDS_INFORMATION).
        if (next == ManualReviewStatus.VERIFIED
                && (!review.isTransactionFound() || !review.isAmountMatches())) {
            throw new IllegalStateException(
                    "This complaint cannot be marked VERIFIED because the submitted transaction "
                    + "was not found or the amount did not match. Record verified evidence first.");
        }

        review.setStatus(next);
        if (comments != null) {
            review.setReviewerComments(comments);
        }

        return ManualReviewResponse.fromEntity(manualReviewRepository.save(review));
    }

    private ManualReview findReview(String reference) {
        return manualReviewRepository.findByReviewReference(reference)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Manual review not found: " + reference));
    }

    private boolean isAllowedTransition(ManualReviewStatus current, ManualReviewStatus next) {
        return switch (current) {
            case PENDING_REVIEW -> next == ManualReviewStatus.UNDER_REVIEW
                    || next == ManualReviewStatus.NEEDS_INFORMATION
                    || next == ManualReviewStatus.REJECTED;
            case UNDER_REVIEW -> next == ManualReviewStatus.NEEDS_INFORMATION
                    || next == ManualReviewStatus.VERIFIED
                    || next == ManualReviewStatus.REJECTED;
            case NEEDS_INFORMATION -> next == ManualReviewStatus.UNDER_REVIEW
                    || next == ManualReviewStatus.REJECTED;
            case VERIFIED, REJECTED -> false;
        };
    }
}
