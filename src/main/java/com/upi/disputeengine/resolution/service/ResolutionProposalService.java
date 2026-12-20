
package com.upi.disputeengine.resolution.service;

import com.upi.disputeengine.common.exception.ConflictException;
import com.upi.disputeengine.common.exception.ResourceNotFoundException;
import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import com.upi.disputeengine.dispute.service.DisputeCaseService;
import com.upi.disputeengine.resolution.dto.ResolutionProposalResponse;
import com.upi.disputeengine.resolution.entity.ProposalStatus;
import com.upi.disputeengine.resolution.entity.ResolutionProposal;
import com.upi.disputeengine.resolution.repository.ResolutionProposalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class ResolutionProposalService {

    private final DisputeCaseRepository disputeCaseRepository;
    private final ResolutionProposalRepository proposalRepository;
    private final ResolutionAIService resolutionAIService;
    private final DisputeCaseService disputeCaseService;

    public ResolutionProposalService(
            DisputeCaseRepository disputeCaseRepository,
            ResolutionProposalRepository proposalRepository,
            ResolutionAIService resolutionAIService,
            DisputeCaseService disputeCaseService) {
        this.disputeCaseRepository = disputeCaseRepository;
        this.proposalRepository = proposalRepository;
        this.resolutionAIService = resolutionAIService;
        this.disputeCaseService = disputeCaseService;
    }

    @Transactional
    public ResolutionProposalResponse generateProposal(String caseReference) {
        DisputeCase disputeCase = disputeCaseRepository
                .findByCaseReference(caseReference)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dispute case not found: " + caseReference));

        if (proposalRepository.existsByDisputeCase_CaseReference(caseReference)) {
            throw new ConflictException(
                    "A resolution proposal already exists for this case.");
        }

        if (disputeCase.getStatus() != DisputeCaseStatus.INVESTIGATING) {
            throw new ConflictException(
                    "Only disputes under investigation can receive a resolution proposal.");
        }

        ResolutionAIService.GeneratedProposal generated =
                resolutionAIService.generateProposal(disputeCase);

        ResolutionProposal proposal = new ResolutionProposal();
        proposal.setDisputeCase(disputeCase);
        proposal.setProposedResolution(generated.proposalText());
        proposal.setPolicyReferences(generated.policyReferences());
        proposal.setStatus(ProposalStatus.PENDING_REVIEW);
        proposal.setCreatedAt(LocalDateTime.now());

        ResolutionProposal saved = proposalRepository.save(proposal);

        disputeCaseService.updateStatus(
                caseReference, DisputeCaseStatus.ACTION_PROPOSED);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResolutionProposalResponse getProposal(String caseReference) {
        ResolutionProposal proposal = proposalRepository
                .findByDisputeCase_CaseReference(caseReference)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resolution proposal not found."));

        return toResponse(proposal);
    }

    @Transactional
    public ResolutionProposalResponse approveProposal(
            String caseReference, String comments) {
        ResolutionProposal proposal = getPendingProposal(caseReference);

        proposal.setStatus(ProposalStatus.APPROVED);
        proposal.setReviewerComments(comments);
        proposal.setReviewedAt(LocalDateTime.now());

        ResolutionProposal saved = proposalRepository.save(proposal);

        disputeCaseService.markResolutionPending(caseReference);

        return toResponse(saved);
    }

    @Transactional
    public ResolutionProposalResponse rejectProposal(
            String caseReference, String comments) {
        ResolutionProposal proposal = getPendingProposal(caseReference);

        proposal.setStatus(ProposalStatus.REJECTED);
        proposal.setReviewerComments(comments);
        proposal.setReviewedAt(LocalDateTime.now());

        ResolutionProposal saved = proposalRepository.save(proposal);

        disputeCaseService.updateStatus(
                caseReference, DisputeCaseStatus.ESCALATED);

        return toResponse(saved);
    }


    @Transactional
    public ResolutionProposalResponse confirmResolution(
            String caseReference, String evidence) {
        if (evidence == null || evidence.isBlank() || evidence.trim().length() < 10) {
            throw new IllegalArgumentException(
                    "Resolution evidence must contain at least 10 characters.");
        }

        ResolutionProposal proposal = proposalRepository
                .findByDisputeCase_CaseReference(caseReference)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resolution proposal not found."));

        if (proposal.getStatus() != ProposalStatus.APPROVED) {
            throw new ConflictException(
                    "Only an approved proposal can be confirmed as resolved.");
        }
        if (proposal.getResolutionEvidence() != null
                && !proposal.getResolutionEvidence().isBlank()) {
            throw new ConflictException("Resolution evidence has already been recorded.");
        }
        if (proposal.getDisputeCase().getStatus() != DisputeCaseStatus.RESOLUTION_PENDING) {
            throw new ConflictException(
                    "The dispute is not waiting for resolution confirmation.");
        }

        proposal.setResolutionEvidence(evidence.trim());
        ResolutionProposal saved = proposalRepository.save(proposal);
        disputeCaseService.completeResolution(caseReference);
        return toResponse(saved);
    }

    private ResolutionProposal getPendingProposal(String caseReference) {
        ResolutionProposal proposal = proposalRepository
                .findByDisputeCase_CaseReference(caseReference)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Resolution proposal not found."));

        if (proposal.getStatus() != ProposalStatus.PENDING_REVIEW) {
            throw new ConflictException(
                    "Proposal has already been reviewed.");
        }

        return proposal;
    }

    private ResolutionProposalResponse toResponse(
            ResolutionProposal proposal) {
        ResolutionProposalResponse response =
                new ResolutionProposalResponse();

                response.setResolutionEvidence(
        proposal.getResolutionEvidence());
        response.setCaseReference(
                proposal.getDisputeCase().getCaseReference());
        response.setProposedResolution(proposal.getProposedResolution());
        response.setPolicyReferences(proposal.getPolicyReferences());
        response.setStatus(proposal.getStatus());
        response.setReviewerComments(proposal.getReviewerComments());
        response.setCreatedAt(proposal.getCreatedAt());
        response.setReviewedAt(proposal.getReviewedAt());

        return response;
    }
}
