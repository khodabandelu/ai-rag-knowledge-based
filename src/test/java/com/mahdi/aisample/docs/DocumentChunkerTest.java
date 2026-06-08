package com.mahdi.aisample.docs;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentChunkerTest {
    @Test
    void splitsOnBlankLines() {
        var chunker = new DocumentChunker();
        String content = "First paragraph about refunds.\n\nSecond paragraph about disputes.";

        assertThat(chunker.chunk(content))
                .containsExactly("First paragraph about refunds.", "Second paragraph about disputes.");
    }

    @Test
    void createsMultipleChunksWhenContentIsLarge() {
        var chunker = new DocumentChunker();
        String content = "A".repeat(650) + "\n\n" + "B".repeat(650);

        assertThat(chunker.chunk(content)).hasSize(2);
    }
}
