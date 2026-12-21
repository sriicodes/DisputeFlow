
package com.upi.disputeengine.dispute.service;

import com.upi.disputeengine.bankrecord.entity.BankRecord;
import com.upi.disputeengine.bankrecord.repository.BankRecordRepository;
import com.upi.disputeengine.deadline.service.DeadlineService;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisputeDetectionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BankRecordRepository bankRecordRepository;

    @Mock
    private DisputeCaseRepository disputeCaseRepository;

    @Mock
    private DeadlineService deadlineService;

    @InjectMocks
    private DisputeDetectionService disputeDetectionService;

    @Test
    void shouldUseEventTimeInsteadOfArrivalTimeWhenDetectingDispute() {

        String transactionId = "UPI-TEST-001";

        LocalDateTime olderEvent = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime newerEvent = LocalDateTime.of(2026, 12, 20, 10, 5);

        LocalDateTime lateArrival = LocalDateTime.of(2026, 12, 20, 11, 0);

        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setAmount(new BigDecimal("500.00"));

        when(transactionRepository.findByTransactionId(transactionId))
                .thenReturn(Optional.of(transaction));

        when(disputeCaseRepository.findByTransaction_TransactionId(transactionId))
                .thenReturn(Optional.empty());

        BankRecord oldPayerRecord = createRecord(
                "PAYER", "NOT_DEBITED", olderEvent, lateArrival);

        BankRecord newPayerRecord = createRecord(
                "PAYER", "DEBITED", newerEvent,
                LocalDateTime.of(2026, 12, 20, 10, 6));

        BankRecord receiverRecord = createRecord(
                "RECEIVER", "NOT_CREDITED", newerEvent,
                LocalDateTime.of(2026, 12, 20, 10, 7));

        when(bankRecordRepository.findByTransaction_TransactionId(transactionId))
                .thenReturn(List.of(
                        oldPayerRecord,
                        newPayerRecord,
                        receiverRecord
                ));

        when(disputeCaseRepository.saveAndFlush(any(DisputeCase.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<DisputeCase> result =
                disputeDetectionService.detectAndCreateCase(transactionId);

        assertTrue(result.isPresent());

        assertEquals(
                "BENEFICIARY_NOT_CREDITED",
                result.get().getIssueType()
        );

        verify(disputeCaseRepository).saveAndFlush(any(DisputeCase.class));
        verify(deadlineService).createDeadline(any(DisputeCase.class));
    }

    private BankRecord createRecord(
            String type,
            String status,
            LocalDateTime eventTime,
            LocalDateTime recordedAt) {

        BankRecord record = new BankRecord();
        record.setBankName("TEST-BANK");
        record.setRecordType(type);
        record.setReportedStatus(status);
        record.setReportedAmount(new BigDecimal("500.00"));
        record.setEventTime(eventTime);
        record.setRecordedAt(recordedAt);

        return record;
    }
}
