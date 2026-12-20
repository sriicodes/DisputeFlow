
package com.upi.disputeengine.rag;

public class RbiDocumentChunk {

    private final String content;
    private final int pageNumber;
    private final int chunkNumber;
    private final String source;

    public RbiDocumentChunk(
            String content,
            int pageNumber,
            int chunkNumber,
            String source) {

        this.content = content;
        this.pageNumber = pageNumber;
        this.chunkNumber = chunkNumber;
        this.source = source;
    }

    public String getContent() {
        return content;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getChunkNumber() {
        return chunkNumber;
    }

    public String getSource() {
        return source;
    }
}
