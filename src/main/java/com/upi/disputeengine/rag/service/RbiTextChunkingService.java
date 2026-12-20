
package com.upi.disputeengine.rag.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.upi.disputeengine.rag.RbiDocumentChunk;

@Service
public class RbiTextChunkingService {

    private static final int CHUNK_SIZE = 1000;
    private static final int OVERLAP = 200;

    public List<RbiDocumentChunk> chunkPages(
            List<String> pages,
            String source) {

        List<RbiDocumentChunk> chunks = new ArrayList<>();

        int chunkNumber = 1;

        for (int pageIndex = 0; pageIndex < pages.size(); pageIndex++) {

            String pageText = pages.get(pageIndex);

            if (pageText == null || pageText.isBlank()) {
                continue;
            }

            int start = 0;

            while (start < pageText.length()) {

                int end = Math.min(
                        start + CHUNK_SIZE,
                        pageText.length()
                );

                String content = pageText
                        .substring(start, end)
                        .trim();

                if (!content.isBlank()) {

                    chunks.add(
                            new RbiDocumentChunk(
                                    content,
                                    pageIndex + 1,
                                    chunkNumber,
                                    source
                            )
                    );

                    chunkNumber++;
                }

                if (end == pageText.length()) {
                    break;
                }

                start = end - OVERLAP;
            }
        }

        return chunks;
    }
}
