package com.example.demo.service.ingestion;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChunkingService {

    private static final int MAX_CHARS = 1200;
    private static final int OVERLAP_CHARS = 200;

    public List<String> chunk(String text) {

        String normalized = text == null ? "" : text.trim();

        if (normalized.isBlank()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        int start = 0;

        while (start < normalized.length()) {
            int end = Math.min(start + MAX_CHARS, normalized.length());
            int split = findSplitPoint(normalized, start, end);

            chunks.add(normalized.substring(start, split).trim());

            if (split >= normalized.length()) {
                break;
            }

            start = Math.max(0, split - OVERLAP_CHARS);
        }

        return chunks;
    }

    public int estimateTokenCount(String text) {
        return Math.max(1, text.length() / 4);
    }

    private int findSplitPoint(String text, int start, int end) {

        if (end >= text.length()) {
            return text.length();
        }

        int paragraphBreak = text.lastIndexOf("\n\n", end);

        if (paragraphBreak > start + MAX_CHARS / 2) {
            return paragraphBreak;
        }

        int sentenceBreak = text.lastIndexOf(". ", end);

        if (sentenceBreak > start + MAX_CHARS / 2) {
            return sentenceBreak + 1;
        }

        int space = text.lastIndexOf(' ', end);

        if (space > start + MAX_CHARS / 2) {
            return space;
        }

        return end;
    }
}
