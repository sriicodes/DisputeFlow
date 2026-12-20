
package com.upi.disputeengine.rag;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.upi.disputeengine.rag.service.RbiPolicyRetrievalService;

@RestController
@RequestMapping("/api/rag")
public class RbiPolicyRetrievalController {

    private final RbiPolicyRetrievalService retrievalService;

    public RbiPolicyRetrievalController(
            RbiPolicyRetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @GetMapping("/retrieve")
    public List<Map<String, Object>> retrievePolicies(
            @RequestParam String question) {

        List<Document> documents =
                retrievalService.retrieveRelevantPolicies(question);

        List<Map<String, Object>> results = new ArrayList<>();

        for (Document document : documents) {

            Map<String, Object> result = new LinkedHashMap<>();

            result.put("content", document.getText());
            result.put("source", document.getMetadata().get("source"));
            result.put("pageNumber",
                    document.getMetadata().get("pageNumber"));
            result.put("chunkNumber",
                    document.getMetadata().get("chunkNumber"));

            results.add(result);
        }

        return results;
    }
}