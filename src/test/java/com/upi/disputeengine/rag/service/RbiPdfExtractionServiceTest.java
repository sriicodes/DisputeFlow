
package com.upi.disputeengine.rag.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class RbiPdfExtractionServiceTest {

    private final RbiPdfExtractionService extractionService =
            new RbiPdfExtractionService();

    @Test
    void shouldExtractTextFromRbiPdf() throws IOException {

        assertNotNull(
                new ClassPathResource("rbi/rbi.pdf").getInputStream(),
                "RBI PDF should exist in resources"
        );

        List<String> pages = extractionService.extractPages();

        assertFalse(
                pages.isEmpty(),
                "PDF should contain extractable text"
        );

        System.out.println("Extracted pages: " + pages.size());

        System.out.println(
                "First page preview:\n" + pages.get(0)
        );
    }
}
