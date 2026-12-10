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
public class ProgressSummaryDto {
    private Integer problemsSolved;
    private Integer problemsAttempted;
    private Long totalSubmissionsCount;
    private Long acceptedSubmissionsCount;
    private Integer streakDays;
    private Double accuracyPercent;
    private Double codingScore;
    private Double aptitudeScore;
    private Double averageAptitudeScore;
    private Double bestAptitudeScore;
    private Double mockInterviewScore;
    private Double placementReadiness;
    private long papersGeneratedCount;
    private long aptitudeTestsCount;
    private boolean hasCodingData;
    private boolean hasAptitudeData;
    private boolean hasSufficientData;

    @Builder.Default
    private Map<String, Integer> topicMastery = new LinkedHashMap<>();

    @Builder.Default
    private Map<String, Integer> difficultyBreakdown = new LinkedHashMap<>();

    @Builder.Default
    private Map<String, Integer> difficultyAttempted = new LinkedHashMap<>();

    @Builder.Default
    private List<String> strongestTopics = new ArrayList<>();

    @Builder.Default
    private List<String> weakestTopics = new ArrayList<>();

    @Builder.Default
    private List<String> improvementAreas = new ArrayList<>();

    @Builder.Default
    private List<DailyActivityDto> weeklyActivity = new ArrayList<>();

    @Builder.Default
    private List<ProgressPointDto> progressTimeline = new ArrayList<>();

    @Builder.Default
    private List<AptitudeScoreSummaryDto> recentAptitudeResults = new ArrayList<>();

    @Builder.Default
    private List<StudyRecommendationDto> recommendations = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyActivityDto {
        private String day;
        private Integer submissionsCount;
        private Integer solvedCount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProgressPointDto {
        private String dateLabel;
        private Double score;
        private Integer submissionsCount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AptitudeScoreSummaryDto {
        private Long id;
        private String category;
        private String difficulty;
        private Integer score;
        private Integer totalQuestions;
        private Double accuracy;
        private String performanceStatus;
        private String completedAtLabel;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StudyRecommendationDto {
        private Integer dayNumber;
        private String title;
        private String topic;
        private String description;
        private String actionType; // Practice, Review, Mock Test
    }
}
