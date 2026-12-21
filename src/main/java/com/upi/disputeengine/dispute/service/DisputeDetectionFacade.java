package com.upi.disputeengine.dispute.service;

import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DisputeDetectionFacade {

    private final DisputeDetectionService detectionService;
    private final DisputeCaseRepository disputeCaseRepository;

    public DisputeDetectionFacade(
            DisputeDetectionService detectionService,
            DisputeCaseRepository disputeCaseRepository) {
        this.detectionService = detectionService;
        this.disputeCaseRepository = disputeCaseRepository;
    }

    public Optional<DisputeCase> detectAndCreateCase(
            String transactionId, String detectionSource) {

        try {
            return detectionService.detectAndCreateCase(
                    transactionId, detectionSource);
        } catch (DataIntegrityViolationException exception) {
            return disputeCaseRepository
                    .findByTransaction_TransactionId(transactionId);
        }
    }
}