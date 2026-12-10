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
public class PortfolioDto {
    private String fullName;
    private String username;
    private String email;
    private String college;
    private String degree;
    private Integer graduationYear;
    private String preferredLanguage;

    private Integer problemsSolved;
    private Integer streakDays;
    private Double accuracyPercent;
    private Double dsaScore;
    private Double aptitudeScore;
    private Double mockInterviewScore;
    private Double placementReadinessScore;
    private String profileStrength;

    @Builder.Default
    private Map<String, Integer> skills = new HashMap<>();

    @Builder.Default
    private List<String> strongTopics = new ArrayList<>();

    @Builder.Default
    private List<String> weakTopics = new ArrayList<>();

    @Builder.Default
    private List<BadgeDto> badges = new ArrayList<>();

    @Builder.Default
    private List<RecentSubmissionDto> recentSubmissions = new ArrayList<>();

    @Builder.Default
    private List<GeneratedPaperSummaryDto> generatedPapers = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BadgeDto {
        private String name;
        private String description;
        private String icon;
        private String category;
        private String earnedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentSubmissionDto {
        private String problemTitle;
        private String difficulty;
        private String status;
        private String language;
        private String submittedAt;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GeneratedPaperSummaryDto {
        private Long id;
        private String title;
        private String subject;
        private String difficulty;
        private Integer questionCount;
        private String createdAt;
    }
}
