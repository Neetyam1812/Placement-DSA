package com.placement.dsa.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AptitudeResultDto {
    private Long resultId;
    private Integer score;
    private Integer totalQuestions;
    private Double accuracy;
    private Integer timeTakenSeconds;
    private String feedback;

    @Builder.Default
    private Integer correctCount = 0;

    @Builder.Default
    private Integer wrongCount = 0;

    @Builder.Default
    private Integer unansweredCount = 0;

    @Builder.Default
    private Double correctPercentage = 0.0;

    @Builder.Default
    private Double wrongPercentage = 0.0;

    @Builder.Default
    private Double unansweredPercentage = 0.0;

    @Builder.Default
    private String performanceStatus = "PASS"; // PASS, NEEDS_IMPROVEMENT, FAIL

    private String category;
    private String difficulty;
    private java.time.LocalDateTime startTime;
    private java.time.LocalDateTime completedAt;

    @Builder.Default
    private Map<String, Integer> categoryScores = new HashMap<>();

    @Builder.Default
    private List<QuestionReviewDto> questionReviews = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class QuestionReviewDto {
        private Long questionId;
        private Integer questionNumber;
        private String question;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private String selectedOption;
        private String correctOption;
        private boolean isCorrect;
        private boolean isAnswered;
        private boolean isMarkedForReview;
        private String explanation;
        private String category;
        private String subTopic;
        private String difficulty;
    }
}
