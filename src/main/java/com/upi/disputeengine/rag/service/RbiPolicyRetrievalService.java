
package com.upi.disputeengine.rag.service;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class RbiPolicyRetrievalService {

    private final VectorStore vectorStore;

    public RbiPolicyRetrievalService(
            @Qualifier("rbiPolicyVectorStore") VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Document> retrieveRelevantPolicies(String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Question cannot be empty."
            );
        }

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question.trim())
                .topK(3)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(searchRequest);

        return documents == null ? List.of() : documents;
    }
}
