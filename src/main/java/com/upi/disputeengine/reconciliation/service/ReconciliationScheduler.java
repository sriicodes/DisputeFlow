package com.upi.disputeengine.reconciliation.service;

import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import com.upi.disputeengine.dispute.service.DisputeDetectionService;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReconciliationScheduler {

    private final TransactionRepository transactionRepository;
    private final DisputeCaseRepository disputeCaseRepository;
    private final DisputeDetectionService disputeDetectionService;

    public ReconciliationScheduler(
            TransactionRepository transactionRepository,
            DisputeCaseRepository disputeCaseRepository,
            DisputeDetectionService disputeDetectionService) {
        this.transactionRepository = transactionRepository;
        this.disputeCaseRepository = disputeCaseRepository;
        this.disputeDetectionService = disputeDetectionService;
    }

    @Scheduled(
            fixedDelayString = "${app.reconciliation.fixed-delay-ms:60000}",
            initialDelayString = "${app.reconciliation.initial-delay-ms:15000}"
    )
    public void scanTransactions() {
        List<Transaction> transactions =
                transactionRepository.findAllByOrderByTransactionTimeAsc();

        int scanned = 0;
        int casesCreated = 0;

        for (Transaction transaction : transactions) {
            scanned++;

            String transactionId = transaction.getTransactionId();

            // One dispute case per transaction. Existing cases are never recreated.
            if (disputeCaseRepository.existsByTransaction_TransactionId(transactionId)) {
                continue;
            }

            if (disputeDetectionService
                    .detectAndCreateCase(transactionId, "AUTOMATED_DETECTION")
                    .isPresent()) {
                casesCreated++;
            }
        }

        if (scanned > 0) {
            System.out.println(
                    "Reconciliation scan complete. Transactions scanned: "
                            + scanned + ", new cases created: " + casesCreated
            );
        }
    }
}
