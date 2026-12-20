package com.upi.disputeengine.manualreview.repository;

import com.upi.disputeengine.manualreview.entity.ManualReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface ManualReviewRepository extends JpaRepository<ManualReview, Long> {

    Optional<ManualReview> findByReviewReference(String reviewReference);

    Optional<ManualReview> findFirstByTransactionIdAndAmountAndTransactionTimeAndComplaintTextOrderByCreatedAtDesc(
            String transactionId,
            BigDecimal amount,
            LocalDateTime transactionTime,
            String complaintText);
}
