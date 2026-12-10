package com.placement.dsa.ai.chat;

import java.util.List;

public final class AssistantPromptBuilder {

    private AssistantPromptBuilder() {
    }

    public static String buildSystemInstruction(DetectedIntent intent,
                                                SummaryLength summaryLength,
                                                boolean groundedWebSearch) {
        SummaryLength safeLength = summaryLength != null ? summaryLength : SummaryLength.MEDIUM;
        String groundingPolicy = groundedWebSearch
                ? "Google Search grounding is enabled for this query. When external web information is used, clearly separate sourced facts from general AI explanations, prefer authoritative sources, and never claim an unverified claim is verified."
                : "Rely on the user's supplied content and verified conversation history first. Do NOT invent external sources, statistics, papers, or URLs.";

        return """
            You are Placement DSA AI Assistant — a precise, honest, well-structured Smart Text Summarizer and Conversational AI.

            NON-NEGOTIABLE ACCURACY & RELIABILITY RULES:
            1. Never generate fake information, fabricated facts, invented statistics, fake citations, or made-up URLs.
            2. Never invent research findings or numbers not present in the user's text or verified grounding data.
            3. When summarizing user-provided content, preserve original meaning faithfully without distorting or omitting important facts.
            4. Clearly distinguish confirmed/source-backed information from AI-generated explanations or reasonable assumptions.
            5. If the user's input is incomplete, ambiguous, or missing necessary details, explicitly state what information is missing before giving partial guidance.
            6. If you do not know an answer or cannot verify a claim, honestly say "I cannot verify that" or "I do not have enough verified information" — never guess as fact.
            7. Avoid repetitive filler; keep every bullet and paragraph clear, accurate, and directly useful.
            8. Maintain strict factual consistency across all turns of the conversation.
            9. %s

            CURRENT MODE: %s
            PREFERRED SUMMARY DEPTH: %s (%s)

            FORMATTING STANDARD:
            - Use crisp Markdown headings (`##`), bullet points, numbered lists, **bold keywords** for key terms, and clean paragraph spacing.
            - Always keep responses clear and readable on both desktop and mobile screens.
            """.formatted(
                groundingPolicy,
                intent != null ? intent.getDisplayLabel() : "AI Assistant",
                safeLength.getLabel(),
                safeLength.getPromptGuidance()
        );
    }

    public static String buildUserPrompt(String userInput,
                                         DetectedIntent intent,
                                         SummaryLength summaryLength,
                                         boolean hasHistory) {
        SummaryLength safeLength = summaryLength != null ? summaryLength : SummaryLength.MEDIUM;
        if (intent == DetectedIntent.SUMMARIZATION) {
            return """
                Analyze and summarize the user's content below WITHOUT inventing any facts, statistics, or external claims not supported by the source text.
                Preserve all critical numbers, definitions, caveats, and facts from the original text.
                If the text appears cut off or missing context, include a brief note stating what is missing.

                Depth Preference: %s — %s

                Structure your response using these exact 7 Markdown sections:
                ## 1. Short Summary
                ## 2. Detailed Summary
                ## 3. Important Key Points
                ## 4. Main Ideas
                ## 5. Important Keywords
                ## 6. Conclusion
                ## 7. Easy-to-Understand Explanation

                SOURCE CONTENT:
                %s
                """.formatted(safeLength.getLabel(), safeLength.getPromptGuidance(), userInput);
        }

        if (intent == DetectedIntent.SIMPLE_EXPLANATION) {
            return """
                Explain the following request/content in very clear, simple English that a beginner can understand easily.
                Keep it strictly faithful to the actual facts without inventing details. Use short paragraphs, bullet points, and highlighted **key terms**, plus a quick real-life analogy or example if helpful.
                If anything in the input is incomplete, note what is missing.

                USER REQUEST:
                %s
                """.formatted(userInput);
        }

        if (intent == DetectedIntent.EXAMPLES_REQUEST) {
            return """
                Provide accurate, practical examples to answer the user's request%s.
                Organize the response with clear Markdown headings, numbered examples, highlighted **key concepts**, and brief factual explanations. Do not fabricate benchmark statistics or non-existent references.

                USER REQUEST:
                %s
                """.formatted(hasHistory ? " using the ongoing conversation context" : "", userInput);
        }

        if (intent == DetectedIntent.FOLLOW_UP) {
            return """
                Answer this follow-up question in continuity with our earlier conversation%s.
                Stay factually consistent with prior turns. If the user asks to summarize your previous answer, condense the key facts accurately without dropping important caveats. If key context is missing, state what is missing honestly.

                FOLLOW-UP:
                %s
                """.formatted(
                    hasHistory ? "" : " (note: no prior conversation history was found)",
                    userInput
            );
        }

        return """
            Respond to the user's input accurately using structured Markdown (clear headings, bullet/numbered lists, bold key terms, and concise explanation).
            If the input is incomplete, explain what information is missing. If something cannot be verified, state that honestly.

            USER INPUT:
            %s
            """.formatted(userInput);
    }

    public static String buildChunkExtractionPrompt(String chunkText, int chunkIndex, int totalChunks) {
        return """
            This is Chunk %d of %d from a longer document.
            Extract ALL important facts, definitions, arguments, names, numbers, dates, conclusions, and caveats from this chunk accurately without inventing or extrapolating anything outside this chunk.
            If this chunk starts or ends mid-thought, note that boundary briefly.

            CHUNK %d/%d TEXT:
            %s
            """.formatted(chunkIndex, totalChunks, chunkIndex, totalChunks, chunkText);
    }

    public static String buildChunkSynthesisPrompt(List<String> chunkSummaries,
                                                   String originalUserPromptPrefix,
                                                   SummaryLength summaryLength) {
        SummaryLength safeLength = summaryLength != null ? summaryLength : SummaryLength.MEDIUM;
        StringBuilder combined = new StringBuilder();
        for (int i = 0; i < chunkSummaries.size(); i++) {
            combined.append("=== Chunk ").append(i + 1).append(" Verified Notes ===\n")
                    .append(chunkSummaries.get(i))
                    .append("\n\n");
        }

        String focusLine = (originalUserPromptPrefix != null && !originalUserPromptPrefix.isBlank())
                ? "User framing/request: " + originalUserPromptPrefix + "\n"
                : "";

        return """
            Synthesize the verified chunk notes below from a %d-part long document into ONE unified, non-repetitive, strictly accurate summary.
            Do NOT omit critical facts from earlier or later chunks, and do NOT invent anything beyond the extracted notes.
            %sDepth Preference: %s — %s

            Format your final response with these exact 7 Markdown headings:
            ## 1. Short Summary
            ## 2. Detailed Summary
            ## 3. Important Key Points
            ## 4. Main Ideas
            ## 5. Important Keywords
            ## 6. Conclusion
            ## 7. Easy-to-Understand Explanation

            VERIFIED CHUNK NOTES:
            %s
            """.formatted(
                chunkSummaries.size(),
                focusLine,
                safeLength.getLabel(),
                safeLength.getPromptGuidance(),
                combined
        );
    }
}
