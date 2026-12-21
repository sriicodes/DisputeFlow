
package com.upi.disputeengine.deadline.service;

import com.upi.disputeengine.deadline.entity.Deadline;
import com.upi.disputeengine.deadline.repository.DeadlineRepository;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.service.DisputeCaseService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeadlineEscalationService {

    private final DeadlineRepository deadlineRepository;
    private final DisputeCaseService disputeCaseService;

    public DeadlineEscalationService(
            DeadlineRepository deadlineRepository,
            DisputeCaseService disputeCaseService) {

        this.deadlineRepository = deadlineRepository;
        this.disputeCaseService = disputeCaseService;
    }

    @Transactional
    public int escalateOverdueDeadlines() {

        List<Deadline> overdueDeadlines =
                deadlineRepository.findByEscalatedFalseAndDueAtBefore(
                        java.time.LocalDateTime.now());

        int escalatedCount = 0;

        for (Deadline deadline : overdueDeadlines) {

            DisputeCase disputeCase = deadline.getDisputeCase();

            DisputeCaseStatus currentStatus =
                    disputeCase.getStatus();

            if (currentStatus == DisputeCaseStatus.OPEN
                    || currentStatus == DisputeCaseStatus.INVESTIGATING
                    || currentStatus == DisputeCaseStatus.ACTION_PROPOSED
                    || currentStatus == DisputeCaseStatus.RESOLUTION_PENDING) {

                disputeCaseService.updateStatus(
                        disputeCase.getCaseReference(),
                        DisputeCaseStatus.ESCALATED);

                deadline.setEscalated(true);
                deadlineRepository.save(deadline);

                escalatedCount++;
            }
        }

        return escalatedCount;
    }
}
