
package com.upi.disputeengine.rag.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class RbiPdfExtractionService {

    public List<String> extractPages() throws IOException {

        ClassPathResource resource =
                new ClassPathResource("rbi/rbi.pdf");

        List<String> extractedPages = new ArrayList<>();

        try (InputStream inputStream = resource.getInputStream();
             PDDocument document = Loader.loadPDF(
                     inputStream.readAllBytes())) {

            PDFTextStripper stripper = new PDFTextStripper();

            int totalPages = document.getNumberOfPages();

            for (int page = 1; page <= totalPages; page++) {

                stripper.setStartPage(page);
                stripper.setEndPage(page);

                String pageText = stripper.getText(document);

                if (pageText != null && !pageText.isBlank()) {
                    extractedPages.add(pageText);
                }
            }

            System.out.println(
                    "RBI PDF extraction completed. Total pages: "
                            + totalPages);

            System.out.println(
                    "Pages containing text: "
                            + extractedPages.size());
        }

        return extractedPages;
    }
}
