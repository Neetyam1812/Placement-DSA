package com.placement.dsa.dto;

import lombok.*;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AptitudeSubmissionDto {
    private Long testId;
    private Long examId;
    private String category; // Quantitative, Logical, Verbal, Mixed
    private String difficulty; // Easy, Medium, Hard, Mixed
    @Builder.Default
    private Integer timeTakenSeconds = 0;
    
    // Map of questionId -> selectedOption (e.g. "A", "B", "C", "D")
    @Builder.Default
    private Map<Long, String> answers = new HashMap<>();

    @Builder.Default
    private java.util.List<Long> markedForReview = new java.util.ArrayList<>();
}
