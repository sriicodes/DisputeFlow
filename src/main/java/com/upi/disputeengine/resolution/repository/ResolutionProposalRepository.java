
package com.upi.disputeengine.resolution.repository;

import com.upi.disputeengine.resolution.entity.ResolutionProposal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResolutionProposalRepository
        extends JpaRepository<ResolutionProposal, Long> {

    Optional<ResolutionProposal> findByDisputeCase_CaseReference(
            String caseReference);

    boolean existsByDisputeCase_CaseReference(
            String caseReference);
}
