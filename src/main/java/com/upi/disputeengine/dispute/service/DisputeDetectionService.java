package com.upi.disputeengine.dispute.service;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import com.upi.disputeengine.bankrecord.repository.BankRecordRepository;
import com.upi.disputeengine.common.exception.ConflictException;
import com.upi.disputeengine.deadline.service.DeadlineService;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DisputeDetectionService {

    private final TransactionRepository transactionRepository;
    private final BankRecordRepository bankRecordRepository;
    private final DisputeCaseRepository disputeCaseRepository;
    private final DeadlineService deadlineService;

    public DisputeDetectionService(
            TransactionRepository transactionRepository,
            BankRecordRepository bankRecordRepository,
            DisputeCaseRepository disputeCaseRepository,
            DeadlineService deadlineService) {
        this.transactionRepository = transactionRepository;
        this.bankRecordRepository = bankRecordRepository;
        this.disputeCaseRepository = disputeCaseRepository;
        this.deadlineService = deadlineService;
    }

    @Transactional
    public Optional<DisputeCase> detectAndCreateCase(String transactionId) {
        return detectAndCreateCase(transactionId, "MANUAL_DETECTION");
    }

    @Transactional
    public Optional<DisputeCase> detectAndCreateCase(
            String transactionId, String detectionSource) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElse(null);
        if (transaction == null) {
            return Optional.empty();
        }

        Optional<DisputeCase> existing = disputeCaseRepository
                .findByTransaction_TransactionId(transactionId);
        if (existing.isPresent()) {
            return existing;
        }

        List<BankRecord> records = bankRecordRepository
                .findByTransaction_TransactionId(transactionId);

        // Use the latest record for each bank-side record type. A later
        // REVERSED/CREDITED record overrides an earlier DEBITED/NOT_CREDITED.
        Optional<BankRecord> payerLatest = latestUnambiguous(records, "PAYER");
        Optional<BankRecord> receiverLatest = latestUnambiguous(records, "RECEIVER");

        if (payerLatest.isEmpty() || receiverLatest.isEmpty()) {
            return Optional.empty();
        }

        BankRecord payer = payerLatest.get();
        BankRecord receiver = receiverLatest.get();

        boolean payerDebited = "DEBITED".equals(payer.getReportedStatus())
                && payer.getReportedAmount() != null
                && transaction.getAmount().compareTo(payer.getReportedAmount()) == 0;

        boolean receiverNotCredited = "NOT_CREDITED".equals(receiver.getReportedStatus())
                && receiver.getReportedAmount() != null
                && transaction.getAmount().compareTo(receiver.getReportedAmount()) == 0;

        if (!payerDebited || !receiverNotCredited) {
            return Optional.empty();
        }

        DisputeCase disputeCase = new DisputeCase();
        disputeCase.setTransaction(transaction);
        disputeCase.setCaseReference("CASE-" + transactionId);
        disputeCase.setIssueType("BENEFICIARY_NOT_CREDITED");
        disputeCase.setDescription(
                "Latest unambiguous simulated bank records indicate payer debit "
                + "and beneficiary non-credit. Officer verification is still required.");
        disputeCase.setStatus(DisputeCaseStatus.OPEN);
        disputeCase.setCreatedAt(LocalDateTime.now());
        disputeCase.setDetectionSource(detectionSource);

        DisputeCase saved = disputeCaseRepository.saveAndFlush(disputeCase);
        deadlineService.createDeadline(saved);
        return Optional.of(saved);
    }

    private Optional<BankRecord> latestUnambiguous(List<BankRecord> records, String type) {
        List<BankRecord> typed = records.stream()
                .filter(r -> type.equalsIgnoreCase(r.getRecordType()))
                .filter(r -> r.getRecordedAt() != null)
                .toList();

        if (typed.isEmpty()) {
            return Optional.empty();
        }

        LocalDateTime latestTime = typed.stream()
                .map(BankRecord::getRecordedAt)
                .max(Comparator.naturalOrder())
                .orElseThrow();

        List<BankRecord> latest = typed.stream()
                .filter(r -> r.getRecordedAt().equals(latestTime))
                .toList();

        // Equal-time conflicting statuses are ambiguous; don't create a case.
        long distinctStatuses = latest.stream()
                .map(BankRecord::getReportedStatus)
                .distinct()
                .count();
        if (distinctStatuses != 1) {
            return Optional.empty();
        }

        // If multiple latest rows agree, require matching amounts too.
        long distinctAmounts = latest.stream()
                .map(r -> r.getReportedAmount() == null ? "null" : r.getReportedAmount().stripTrailingZeros().toPlainString())
                .distinct()
                .count();
        if (distinctAmounts != 1) {
            return Optional.empty();
        }

        return latest.stream().findFirst();
    }
}
