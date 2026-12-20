
package com.upi.disputeengine.rag.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.upi.disputeengine.rag.RbiDocumentChunk;

@Service
public class RbiDocumentIngestionService {

    private final RbiPdfExtractionService extractionService;
    private final RbiTextChunkingService chunkingService;
    private final VectorStore vectorStore;
    private final JdbcTemplate ragJdbcTemplate;

    public RbiDocumentIngestionService(
            RbiPdfExtractionService extractionService,
            RbiTextChunkingService chunkingService,
            @Qualifier("rbiPolicyVectorStore") VectorStore vectorStore,
            @Qualifier("ragJdbcTemplate") JdbcTemplate ragJdbcTemplate) {

        this.extractionService = extractionService;
        this.chunkingService = chunkingService;
        this.vectorStore = vectorStore;
        this.ragJdbcTemplate = ragJdbcTemplate;
    }

    public int ingestRbiDocument() throws IOException {

        // Step 1: Check whether this document already exists
        Integer existingChunks = ragJdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM rbi_policy_vectors " +
                "WHERE metadata ->> 'source' = ?",
                Integer.class,
                "rbi.pdf"
        );

        if (existingChunks != null && existingChunks > 0) {
            throw new IllegalStateException(
                    "rbi.pdf has already been ingested. "
                    + "Existing chunks: " + existingChunks
            );
        }

        // Step 2: Extract text from the RBI PDF
        List<String> pages = extractionService.extractPages();

        // Step 3: Split extracted text into chunks
        List<RbiDocumentChunk> chunks =
                chunkingService.chunkPages(pages, "rbi.pdf");

        if (chunks.isEmpty()) {
            throw new IllegalStateException(
                    "No text chunks found in the RBI PDF."
            );
        }

        // Step 4: Convert chunks into Spring AI Documents
        List<Document> documents = new ArrayList<>();

        for (RbiDocumentChunk chunk : chunks) {

            String documentId = java.util.UUID.nameUUIDFromBytes(
        (chunk.getSource()
                + "-page-" + chunk.getPageNumber()
                + "-chunk-" + chunk.getChunkNumber())
                .getBytes(java.nio.charset.StandardCharsets.UTF_8)
).toString();

            Document document = Document.builder()
                    .id(documentId)
                    .text(chunk.getContent())
                    .metadata("source", chunk.getSource())
                    .metadata("pageNumber", chunk.getPageNumber())
                    .metadata("chunkNumber", chunk.getChunkNumber())
                    .build();

            documents.add(document);
        }

        // Step 5: Generate embeddings and store documents
        vectorStore.add(documents);

        System.out.println("RBI document ingestion completed!");
        System.out.println("Total pages extracted: " + pages.size());
        System.out.println("Total chunks stored: " + documents.size());

        return documents.size();
    }
}
