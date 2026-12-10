package com.placement.dsa.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperCustomizationDto {
    private Long paperId;
    private Integer questionNumber;
    private String instruction; // e.g. "Make Question 5 harder", "Replace Question 8", "Convert Q10 to coding"
    private String targetType; // Optional override: MCQ, Coding Question, etc.
    private String targetDifficulty; // Optional override: Easy, Medium, Hard
    private Integer customMarks;
}
