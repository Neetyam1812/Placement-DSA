package com.placement.dsa.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiReviewResponseDto {
    private String correctness; // e.g. "Optimal & Correct", "Suboptimal", "Potential Edge Case Bug"
    private String timeComplexity; // e.g. "O(n) - Linear Time"
    private String spaceComplexity; // e.g. "O(n) - Auxiliary Hash Map"
    private String optimizationSuggestion;
    private String betterApproach;
    private String codeQualityNotes;
    private String detailedFeedback;
    private boolean fallbackMode;

    @Builder.Default
    private List<String> keyStrengths = new ArrayList<>();

    @Builder.Default
    private List<String> suggestions = new ArrayList<>();
}
