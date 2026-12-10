package com.placement.dsa.ai.chat;

import java.util.ArrayList;
import java.util.List;

public final class TextChunker {

    private TextChunker() {
    }

    /**
     * Splits lengthy text along paragraph, newline, sentence, or whitespace boundaries
     * without silently dropping any content.
     */
    public static List<String> chunkText(String rawText, int maxChunkChars, int overlapChars) {
        List<String> chunks = new ArrayList<>();
        if (rawText == null || rawText.isBlank()) {
            return chunks;
        }
        String text = rawText.trim();
        int safeMax = Math.max(500, maxChunkChars);
        int safeOverlap = Math.max(0, Math.min(overlapChars, safeMax / 4));

        if (text.length() <= safeMax) {
            chunks.add(text);
            return chunks;
        }

        int start = 0;
        int len = text.length();
        while (start < len) {
            int remaining = len - start;
            if (remaining <= safeMax) {
                String tail = text.substring(start).trim();
                if (!tail.isEmpty()) {
                    chunks.add(tail);
                }
                break;
            }

            int hardEnd = start + safeMax;
            int splitAt = findBestBoundary(text, start, hardEnd);
            String piece = text.substring(start, splitAt).trim();
            if (!piece.isEmpty()) {
                chunks.add(piece);
            }

            int nextStart = splitAt - safeOverlap;
            if (nextStart <= start) {
                nextStart = splitAt;
            }
            start = nextStart;
            while (start < len && Character.isWhitespace(text.charAt(start))) {
                start++;
            }
        }
        return chunks;
    }

    private static int findBestBoundary(String text, int start, int hardEnd) {
        int minPreferred = start + (hardEnd - start) / 2;

        int para = text.lastIndexOf("\n\n", hardEnd);
        if (para >= minPreferred) {
            return para;
        }

        int line = text.lastIndexOf('\n', hardEnd);
        if (line >= minPreferred) {
            return line;
        }

        for (int i = hardEnd - 1; i >= minPreferred; i--) {
            char c = text.charAt(i);
            if ((c == '.' || c == '!' || c == '?') && i + 1 < text.length() && Character.isWhitespace(text.charAt(i + 1))) {
                return i + 1;
            }
        }

        int space = text.lastIndexOf(' ', hardEnd);
        if (space > start) {
            return space;
        }

        return hardEnd;
    }
}
