
package com.upi.disputeengine.rag;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.upi.disputeengine.rag.service.RbiDocumentIngestionService;

@RestController
@RequestMapping("/api/rag")
public class RbiIngestionController {

    private final RbiDocumentIngestionService ingestionService;

    public RbiIngestionController(
            RbiDocumentIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, Object>> ingestRbiDocument()
            throws IOException {

        int totalChunks = ingestionService.ingestRbiDocument();

        return ResponseEntity.ok(
                Map.of(
                        "status", "SUCCESS",
                        "message", "RBI document ingested successfully",
                        "totalChunks", totalChunks
                )
        );
    }
}
