
package com.upi.disputeengine.deadline.service;

import com.upi.disputeengine.deadline.entity.Deadline;
import com.upi.disputeengine.deadline.repository.DeadlineRepository;
import com.upi.disputeengine.dispute.entity.DisputeCase;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeadlineService {

    private final DeadlineRepository deadlineRepository;

    @Value("${dispute.deadline.hours:72}")
    private long deadlineHours;

    public DeadlineService(DeadlineRepository deadlineRepository) {
        this.deadlineRepository = deadlineRepository;
    }

    // Create a deadline for a dispute
    @Transactional
    public Deadline createDeadline(DisputeCase disputeCase) {

        // Prevent duplicate deadlines
        return deadlineRepository.findByDisputeCase(disputeCase)
                .orElseGet(() -> {

                    LocalDateTime createdAt = LocalDateTime.now();

                    LocalDateTime dueAt =
                            createdAt.plusHours(deadlineHours);

                    Deadline deadline = new Deadline(
                            disputeCase,
                            createdAt,
                            dueAt
                    );

                    return deadlineRepository.save(deadline);
                });
    }

    // Retrieve deadline for a particular dispute
    @Transactional(readOnly = true)
    public Deadline getDeadline(DisputeCase disputeCase) {

        return deadlineRepository.findByDisputeCase(disputeCase)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Deadline not found for dispute: "
                                + disputeCase.getCaseReference()));
    }

    // Find all deadlines that have passed and are not escalated
    @Transactional(readOnly = true)
    public List<Deadline> getOverdueDeadlines() {

        return deadlineRepository
                .findByEscalatedFalseAndDueAtBefore(LocalDateTime.now());
    }
}
