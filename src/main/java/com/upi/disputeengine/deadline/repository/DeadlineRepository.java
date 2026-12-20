
package com.upi.disputeengine.deadline.repository;

import com.upi.disputeengine.deadline.entity.Deadline;
import com.upi.disputeengine.dispute.entity.DisputeCase;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeadlineRepository extends JpaRepository<Deadline, Long> {

    Optional<Deadline> findByDisputeCase(DisputeCase disputeCase);

    List<Deadline> findByEscalatedFalse();

    List<Deadline> findByEscalatedFalseAndDueAtBefore(
            java.time.LocalDateTime dateTime);
}
