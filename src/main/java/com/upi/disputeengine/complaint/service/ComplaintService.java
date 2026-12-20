
package com.upi.disputeengine.complaint.service;

import com.upi.disputeengine.complaint.dto.ComplaintRequest;
import com.upi.disputeengine.complaint.dto.ComplaintResponse;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.service.DisputeDetectionService;
import com.upi.disputeengine.manualreview.dto.ManualReviewResponse;
import com.upi.disputeengine.manualreview.service.ManualReviewService;
import com.upi.disputeengine.transaction.entity.Transaction;
import com.upi.disputeengine.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
public class ComplaintService {

    private final ComplaintAIService complaintAIService;
    private final TransactionRepository transactionRepository;
    private final DisputeDetectionService disputeDetectionService;
    private final ManualReviewService manualReviewService;

    public ComplaintService(
            ComplaintAIService complaintAIService,
            TransactionRepository transactionRepository,
            DisputeDetectionService disputeDetectionService,
            ManualReviewService manualReviewService) {

        this.complaintAIService = complaintAIService;
        this.transactionRepository = transactionRepository;
        this.disputeDetectionService = disputeDetectionService;
        this.manualReviewService = manualReviewService;
    }

    @Transactional
    public ComplaintResponse processComplaint(ComplaintRequest request) {

        ComplaintResponse response =
                complaintAIService.understandComplaint(
                        request.getComplaintText()
                );

        response.setTransactionId(request.getTransactionId().trim());
        response.setAmount(request.getAmount());

        Optional<Transaction> transactionOptional =
                transactionRepository.findByTransactionId(
                        request.getTransactionId().trim()
                );

        if (transactionOptional.isEmpty()) {

            response.setTransactionFound(false);
            response.setAmountMatches(false);

            return sendForManualReview(
                    request,
                    response,
                    "Transaction ID was not found in the simulated transaction records."
            );
        }

        Transaction transaction = transactionOptional.get();

        response.setTransactionFound(true);

        boolean amountMatches =
                transaction.getAmount().compareTo(request.getAmount()) == 0;

        response.setAmountMatches(amountMatches);

        boolean timeMatches =
                ChronoUnit.MINUTES.between(
                        transaction.getTransactionTime(),
                        request.getTransactionTime()
                ) == 0;

        if (!amountMatches || !timeMatches) {

            String reason = !amountMatches && !timeMatches
                    ? "Submitted amount and transaction time do not match the transaction records."
                    : !amountMatches
                    ? "Submitted amount does not match the transaction records."
                    : "Submitted transaction time does not match the transaction records.";

            return sendForManualReview(
                    request,
                    response,
                    reason
            );
        }

        if (!"BENEFICIARY_NOT_CREDITED".equals(
                response.getIssueType())) {

            return sendForManualReview(
                    request,
                    response,
                    "The transaction details match, but this complaint category requires manual handling: "
                            + response.getIssueType()
            );
        }

        Optional<DisputeCase> disputeOptional =
                disputeDetectionService.detectAndCreateCase(
                        transaction.getTransactionId(),
                        "CUSTOMER_COMPLAINT"
                );

        if (disputeOptional.isEmpty()) {

            return sendForManualReview(
                    request,
                    response,
                    "Payer and receiver bank records do not confirm the reported mismatch."
            );
        }

        DisputeCase disputeCase = disputeOptional.get();

        response.setValidationMessage(
                "Complaint analyzed successfully. Case "
                        + disputeCase.getCaseReference()
                        + " is available with status "
                        + disputeCase.getStatus() + "."
        );

        return response;
    }

    private ComplaintResponse sendForManualReview(
            ComplaintRequest request,
            ComplaintResponse response,
            String reason) {

        ManualReviewResponse review =
                manualReviewService.createReview(
                        request,
                        response,
                        reason
                );

        response.setManualReviewReference(
                review.getReviewReference()
        );

        response.setManualReviewStatus(
                review.getStatus().name()
        );

        response.setValidationMessage(
                reason + " Complaint saved for manual verification. "
                        + "Review reference: "
                        + review.getReviewReference()
        );

        return response;
    }
}
