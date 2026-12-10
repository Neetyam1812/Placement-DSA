package com.placement.dsa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "mock_interviews")
public class MockInterview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String companyName; // e.g. Microsoft, Amazon, TCS

    @Column(nullable = false)
    private String interviewType; // Technical, DSA, HR, Comprehensive

    @Builder.Default
    private String difficulty = "Medium";

    @Builder.Default
    private Integer durationMinutes = 20;

    @Builder.Default
    private String interviewMode = "voice"; // voice, voice_transcript, text

    @Builder.Default
    private Double technicalScore = 0.0;
    @Builder.Default
    private Double problemSolvingScore = 0.0;
    @Builder.Default
    private Double communicationScore = 0.0;
    @Builder.Default
    private Double dsaScore = 0.0;
    @Builder.Default
    private Double conceptualClarityScore = 0.0;
    @Builder.Default
    private Double overallScore = 0.0;

    @Builder.Default
    private Integer totalQuestions = 0;
    @Builder.Default
    private Integer questionsAttempted = 0;
    @Builder.Default
    private Integer correctAnswers = 0;
    @Builder.Default
    private Integer partialAnswers = 0;
    @Builder.Default
    private Integer incorrectAnswers = 0;
    @Builder.Default
    private Integer unansweredQuestions = 0;

    @Builder.Default
    private Double correctPercentage = 0.0;
    @Builder.Default
    private Double partialPercentage = 0.0;
    @Builder.Default
    private Double wrongPercentage = 0.0;
    @Builder.Default
    private Double averageAnswerScore = 0.0;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String improvements;

    @Column(columnDefinition = "TEXT")
    private String strongestTopics;

    @Column(columnDefinition = "TEXT")
    private String weakestTopics;

    @Column(columnDefinition = "TEXT")
    private String studyPlan;

    @Column(columnDefinition = "TEXT")
    private String transcript;

    @Builder.Default
    private String status = "IN_PROGRESS"; // IN_PROGRESS, COMPLETED, ABANDONED

    @Builder.Default
    private String result = "PENDING"; // PASS, NEEDS_IMPROVEMENT, FAIL, PENDING

    @Builder.Default
    private Integer currentQuestionNumber = 0;

    @OneToMany(mappedBy = "mockInterview", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<MockInterviewQuestion> questions = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime date;

    private LocalDateTime endTime;
}
