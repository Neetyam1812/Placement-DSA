package com.placement.dsa.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperQuestionDto {
    private Long id;
    private Integer questionNumber;
    private String sectionName;
    private String questionText;
    private String questionType; // MCQ, Short Answer, Long Answer, Coding Question, etc.
    private Integer marks;
    private String difficulty;
    @Builder.Default
    private List<String> options = new ArrayList<>();
    private String correctAnswer;
    private String explanation;
    private String sampleAnswer;
}
