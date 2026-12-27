package com.localagent.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentSplitTest {

    @Test
    void cutsAtLineBoundariesAndKeepsEveryLine() {
        String text = "dòng nội dung số một hai ba bốn năm\n".repeat(200);
        List<String> chunks = DocumentContext.splitIntoChunks(text);
        assertTrue(chunks.size() > 1);
        for (String chunk : chunks) {
            assertTrue(chunk.length() <= 1500);
            assertTrue(chunk.startsWith("dòng") && chunk.endsWith("\n"), chunk);
        }
    }

    @Test
    void splitsTextWithoutAnyBoundary() {
        List<String> chunks = DocumentContext.splitIntoChunks("a".repeat(5000));
        assertTrue(chunks.stream().allMatch(chunk -> !chunk.isEmpty() && chunk.length() <= 1500));
        assertEquals(5000, chunks.stream().mapToInt(String::length).sum() - 200 * (chunks.size() - 1));
    }

    @Test
    void keepsShortTextWhole() {
        assertEquals(List.of("ngắn"), DocumentContext.splitIntoChunks("ngắn"));
    }
}
