
package com.upi.disputeengine.manualreview.controller;

import com.upi.disputeengine.manualreview.dto.ManualReviewResponse;
import com.upi.disputeengine.manualreview.dto.ManualReviewUpdateRequest;
import com.upi.disputeengine.manualreview.service.ManualReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manual-reviews")
@CrossOrigin(origins = "http://localhost:5173")
public class ManualReviewController {

    private final ManualReviewService manualReviewService;

    public ManualReviewController(
            ManualReviewService manualReviewService) {
        this.manualReviewService = manualReviewService;
    }

    @GetMapping
    public ResponseEntity<List<ManualReviewResponse>> getAllReviews() {
        return ResponseEntity.ok(
                manualReviewService.getAllReviews()
        );
    }

    @GetMapping("/{reference}")
    public ResponseEntity<ManualReviewResponse> getReview(
            @PathVariable String reference) {

        return ResponseEntity.ok(
                manualReviewService.getReview(reference)
        );
    }

    @PatchMapping("/{reference}/status")
    public ResponseEntity<ManualReviewResponse> updateReview(
            @PathVariable String reference,
            @Valid @RequestBody ManualReviewUpdateRequest request) {

        return ResponseEntity.ok(
                manualReviewService.updateReview(reference, request)
        );
    }
}
