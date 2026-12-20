
package com.upi.disputeengine.dispute.repository;

import com.upi.disputeengine.dispute.entity.DisputeCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DisputeCaseRepository
        extends JpaRepository<DisputeCase, Long> {

    Optional<DisputeCase> findByCaseReference(String caseReference);

    Optional<DisputeCase> findByTransaction_TransactionId(
            String transactionId);

    boolean existsByTransaction_TransactionId(
            String transactionId);
}
