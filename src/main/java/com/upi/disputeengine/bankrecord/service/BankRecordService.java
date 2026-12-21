
package com.upi.disputeengine.bankrecord.service;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import com.upi.disputeengine.bankrecord.repository.BankRecordRepository;
import com.upi.disputeengine.common.exception.ResourceNotFoundException;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class BankRecordService {

    private final BankRecordRepository bankRecordRepository;
    private final TransactionRepository transactionRepository;

    public BankRecordService(
            BankRecordRepository bankRecordRepository,
            TransactionRepository transactionRepository) {
        this.bankRecordRepository = bankRecordRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public BankRecord createBankRecord(
            String transactionId, BankRecord bankRecord) {

        Transaction transaction = transactionRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found: " + transactionId));

        if (bankRecord.getBankName() == null
                || bankRecord.getBankName().isBlank()) {
            throw new IllegalArgumentException("Bank name is required.");
        }

        if (bankRecord.getReportedAmount() == null
                || bankRecord.getReportedAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Reported amount must be greater than zero.");
        }

        String type = normalize(bankRecord.getRecordType());
        String status = normalize(bankRecord.getReportedStatus());

        boolean valid = switch (type) {
            case "PAYER" ->
                    List.of("DEBITED", "NOT_DEBITED", "REVERSED")
                            .contains(status);
            case "RECEIVER" ->
                    List.of("CREDITED", "NOT_CREDITED")
                            .contains(status);
            default -> false;
        };

        if (!valid) {
            throw new IllegalArgumentException(
                    "Unsupported bank record type/status combination: "
                            + type + "/" + status);
        }

        LocalDateTime eventTime = bankRecord.getEventTime();

        if (eventTime == null) {
            throw new IllegalArgumentException(
                    "Bank event time is required.");
        }

        if (eventTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Bank event time cannot be in the future.");
        }

        bankRecord.setTransaction(transaction);
        bankRecord.setRecordType(type);
        bankRecord.setReportedStatus(status);
        bankRecord.setBankName(bankRecord.getBankName().trim());
        bankRecord.setEventTime(eventTime);
        bankRecord.setRecordedAt(LocalDateTime.now());

        return bankRecordRepository.save(bankRecord);
    }

    @Transactional(readOnly = true)
    public List<BankRecord> getRecordsByTransaction(
            String transactionId) {
        return bankRecordRepository
                .findByTransaction_TransactionId(transactionId);
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Bank record type and status are required.");
        }

        return value.trim().toUpperCase(Locale.ROOT);
    }
}
