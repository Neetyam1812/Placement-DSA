package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "aptitude_results", indexes = {
        @Index(name = "idx_apt_result_user", columnList = "user_id"),
        @Index(name = "idx_apt_result_user_completed", columnList = "user_id, completed_at"),
        @Index(name = "idx_apt_result_user_status", columnList = "user_id, status")
})
public class AptitudeResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id")
    private AptitudeTest test;

    @Builder.Default
    private Integer score = 0;

    @Builder.Default
    private Integer totalQuestions = 10;

    @Builder.Default
    private Double accuracy = 0.0;

    @Builder.Default
    private Integer timeTakenSeconds = 0;

    @Builder.Default
    private String category = "Mixed Aptitude Test";

    @Builder.Default
    private String difficulty = "Medium";

    private LocalDateTime startTime;

    private LocalDateTime expiryTime;

    @Builder.Default
    private String status = "COMPLETED"; // IN_PROGRESS, COMPLETED, EXPIRED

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

    @Column(columnDefinition = "TEXT")
    private String questionIdsJson; // JSON array of question IDs in exam order

    @Column(columnDefinition = "TEXT")
    private String markedForReviewJson; // JSON array of marked question IDs

    @Column(columnDefinition = "TEXT")
    private String categoryScoresJson; // {"Quantitative": 80, "Logical": 70, "Verbal": 90}

    @Column(columnDefinition = "TEXT")
    private String userAnswersJson;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime completedAt;
}
