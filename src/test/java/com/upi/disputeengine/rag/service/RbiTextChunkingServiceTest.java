
package com.upi.disputeengine.rag.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.upi.disputeengine.rag.RbiDocumentChunk;

class RbiTextChunkingServiceTest {

    private final RbiTextChunkingService chunkingService =
            new RbiTextChunkingService();

    @Test
    void shouldSplitTextIntoOverlappingChunks() {

        String pageText = "A".repeat(2500);

        List<RbiDocumentChunk> chunks =
                chunkingService.chunkPages(
                        List.of(pageText),
                        "rbi.pdf"
                );

        assertEquals(3, chunks.size());

        assertEquals(1, chunks.get(0).getPageNumber());
        assertEquals(1, chunks.get(0).getChunkNumber());

        assertEquals(2, chunks.get(1).getChunkNumber());

        assertEquals(1000, chunks.get(0).getContent().length());
        assertEquals(1000, chunks.get(1).getContent().length());

        assertEquals("rbi.pdf", chunks.get(0).getSource());

        assertTrue(
                chunks.get(0).getContent().endsWith(
                        chunks.get(1).getContent().substring(0, 200)
                )
        );

        assertEquals(900, chunks.get(2).getContent().length());
        assertFalse(chunks.get(2).getContent().isBlank());

        System.out.println("Total chunks: " + chunks.size());
    }
}