
package com.upi.disputeengine.resolution.controller;

import com.upi.disputeengine.resolution.dto.ResolutionProposalResponse;
import com.upi.disputeengine.resolution.dto.ReviewRequest;
import com.upi.disputeengine.resolution.dto.ResolutionConfirmationRequest;
import com.upi.disputeengine.resolution.service.ResolutionProposalService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resolutions")
public class ResolutionProposalController {

    private final ResolutionProposalService proposalService;

    public ResolutionProposalController(
            ResolutionProposalService proposalService) {
        this.proposalService = proposalService;
    }

    @PostMapping("/{caseReference}/generate")
    public ResolutionProposalResponse generateProposal(
            @PathVariable String caseReference) {

        return proposalService.generateProposal(caseReference);
    }

    @GetMapping("/{caseReference}")
    public ResolutionProposalResponse getProposal(
            @PathVariable String caseReference) {

        return proposalService.getProposal(caseReference);
    }

    @PostMapping("/{caseReference}/approve")
    public ResolutionProposalResponse approveProposal(
            @PathVariable String caseReference,
            @Valid @RequestBody ReviewRequest request) {

        return proposalService.approveProposal(
                caseReference,
                request.getComments()
        );
    }

    @PostMapping("/{caseReference}/confirm-resolution")
    public ResolutionProposalResponse confirmResolution(
            @PathVariable String caseReference,
            @Valid @RequestBody ResolutionConfirmationRequest request) {
        return proposalService.confirmResolution(caseReference, request.getEvidence());
    }

    @PostMapping("/{caseReference}/reject")
    public ResolutionProposalResponse rejectProposal(
            @PathVariable String caseReference,
            @Valid @RequestBody ReviewRequest request) {

        return proposalService.rejectProposal(
                caseReference,
                request.getComments()
        );
    }
}
