
package com.upi.disputeengine.complaint.controller;

import com.upi.disputeengine.complaint.dto.ComplaintRequest;
import com.upi.disputeengine.complaint.dto.ComplaintResponse;
import com.upi.disputeengine.complaint.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/complaints")
@CrossOrigin(origins = "http://localhost:5173")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<ComplaintResponse> analyzeComplaint(
            @Valid @RequestBody ComplaintRequest request) {

        ComplaintResponse response =
                complaintService.processComplaint(request);

        return ResponseEntity.ok(response);
    }
}
