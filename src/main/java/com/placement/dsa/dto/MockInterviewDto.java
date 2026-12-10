package com.placement.dsa.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MockInterviewDto {
    private Long id;
    private String companyName;
    private String interviewType;
    private String difficulty;
    private Integer durationMinutes;
    private String interviewMode;
    private Integer score;
    private Double technicalScore;
    private Double problemSolvingScore;
    private Double communicationScore;
    private Double dsaScore;
    private Double conceptualClarityScore;
    private Double overallScore;

    private Integer totalQuestions;
    private Integer questionsAttempted;
    private Integer correctAnswers;
    private Integer partialAnswers;
    private Integer incorrectAnswers;
    private Integer unansweredQuestions;

    private Double correctPercentage;
    private Double partialPercentage;
    private Double wrongPercentage;
    private Double averageAnswerScore;
    private String feedback;
    private String overallFeedback;
    private String strengths;
    private String improvements;
    private String areasForImprovement;
    private String hireRecommendation;
    private String result; // PASS, NEEDS_IMPROVEMENT, FAIL
    private String status; // IN_PROGRESS, COMPLETED
    private boolean fallbackMode;

    @Builder.Default
    private List<String> strongestTopics = new ArrayList<>();

    @Builder.Default
    private List<String> weakestTopics = new ArrayList<>();

    @Builder.Default
    private List<String> recommendations = new ArrayList<>();

    @Builder.Default
    private Map<String, Double> categoryScores = new LinkedHashMap<>();

    @Builder.Default
    private List<QuestionResponseDto> questions = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuestionResponseDto {
        private Integer questionNumber;
        private String questionText;
        private String studentAnswer;
        private String aiFeedback;
        private Double score;
        private String classification;
    }
}
