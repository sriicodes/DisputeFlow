package com.upi.disputeengine.dispute.service;

import com.upi.disputeengine.common.exception.ConflictException;
import com.upi.disputeengine.common.exception.ResourceNotFoundException;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DisputeCaseService {

    private final DisputeCaseRepository disputeCaseRepository;

    public DisputeCaseService(DisputeCaseRepository disputeCaseRepository) {
        this.disputeCaseRepository = disputeCaseRepository;
    }

    // General workflow transitions. RESOLUTION_PENDING and RESOLVED are
    // intentionally excluded; only the resolution service can perform them.
    @Transactional
    public DisputeCase updateStatus(String caseReference, DisputeCaseStatus newStatus) {
        DisputeCase disputeCase = findCase(caseReference);
        DisputeCaseStatus current = disputeCase.getStatus();

        if (newStatus == null || !isGeneralTransition(current, newStatus)) {
            throw new ConflictException(
                    "Invalid status transition: " + current + " -> " + newStatus);
        }

        disputeCase.setStatus(newStatus);
        return disputeCaseRepository.save(disputeCase);
    }

    @Transactional
    public DisputeCase markResolutionPending(String caseReference) {
        DisputeCase disputeCase = findCase(caseReference);
        if (disputeCase.getStatus() != DisputeCaseStatus.ACTION_PROPOSED) {
            throw new ConflictException(
                    "Only a case with an action proposal can move to RESOLUTION_PENDING.");
        }
        disputeCase.setStatus(DisputeCaseStatus.RESOLUTION_PENDING);
        return disputeCaseRepository.save(disputeCase);
    }

    @Transactional
    public DisputeCase completeResolution(String caseReference) {
        DisputeCase disputeCase = findCase(caseReference);
        if (disputeCase.getStatus() != DisputeCaseStatus.RESOLUTION_PENDING) {
            throw new ConflictException(
                    "Only a case awaiting resolution evidence can be marked RESOLVED.");
        }
        disputeCase.setStatus(DisputeCaseStatus.RESOLVED);
        return disputeCaseRepository.save(disputeCase);
    }

    private DisputeCase findCase(String caseReference) {
        return disputeCaseRepository.findByCaseReference(caseReference)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dispute case not found: " + caseReference));
    }

    private boolean isGeneralTransition(DisputeCaseStatus current, DisputeCaseStatus next) {
        return switch (current) {
            case OPEN -> next == DisputeCaseStatus.INVESTIGATING
                    || next == DisputeCaseStatus.ESCALATED
                    || next == DisputeCaseStatus.REJECTED;
            case INVESTIGATING -> next == DisputeCaseStatus.ACTION_PROPOSED
                    || next == DisputeCaseStatus.ESCALATED
                    || next == DisputeCaseStatus.REJECTED;
            case ACTION_PROPOSED -> next == DisputeCaseStatus.ESCALATED;
            case RESOLUTION_PENDING -> next == DisputeCaseStatus.ESCALATED;
            case ESCALATED -> next == DisputeCaseStatus.INVESTIGATING;
            case RESOLVED, REJECTED -> false;
        };
    }
}
