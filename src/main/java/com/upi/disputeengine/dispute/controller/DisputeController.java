
package com.upi.disputeengine.dispute.controller;

import com.upi.disputeengine.dispute.entity.DisputeCase;
import com.upi.disputeengine.dispute.entity.DisputeCaseStatus;
import com.upi.disputeengine.dispute.repository.DisputeCaseRepository;
import com.upi.disputeengine.dispute.service.DisputeCaseService;
import com.upi.disputeengine.dispute.service.DisputeDetectionFacade;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
public class DisputeController {

    private final DisputeDetectionFacade disputeDetectionFacade;
    private final DisputeCaseService disputeCaseService;
    private final DisputeCaseRepository disputeCaseRepository;

    public DisputeController(
            DisputeDetectionFacade disputeDetectionFacade,
            DisputeCaseService disputeCaseService,
            DisputeCaseRepository disputeCaseRepository) {

        this.disputeDetectionFacade = disputeDetectionFacade;
        this.disputeCaseService = disputeCaseService;
        this.disputeCaseRepository = disputeCaseRepository;
    }

    @PostMapping("/detect/{transactionId}")
    public ResponseEntity<?> detectDispute(
            @PathVariable String transactionId) {

        return disputeDetectionFacade
                .detectAndCreateCase(transactionId, "MANUAL_DETECTION")
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("No dispute detected"));
    }

    @GetMapping
    public List<DisputeCase> getAllDisputes() {
        return disputeCaseRepository.findAll();
    }

    @GetMapping("/{caseReference}")
    public ResponseEntity<DisputeCase> getDispute(
            @PathVariable String caseReference) {

        return disputeCaseRepository
                .findByCaseReference(caseReference)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{caseReference}/status")
    public DisputeCase updateStatus(
            @PathVariable String caseReference,
            @RequestParam DisputeCaseStatus status) {

        return disputeCaseService.updateStatus(caseReference, status);
    }
}
