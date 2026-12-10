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
@Table(name = "submissions", indexes = {
        @Index(name = "idx_submission_user", columnList = "user_id"),
        @Index(name = "idx_submission_problem", columnList = "problem_id"),
        @Index(name = "idx_submission_user_status", columnList = "user_id, status"),
        @Index(name = "idx_submission_user_problem", columnList = "user_id, problem_id"),
        @Index(name = "idx_submission_submitted_at", columnList = "submitted_at")
})
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private DailyProblem problem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String code;

    @Column(nullable = false)
    private String language; // Java, Python, C++, C

    @Column(nullable = false)
    private String status; // Accepted, Needs Optimization, Wrong Answer, Time Limit Exceeded, Compilation Error

    @Builder.Default
    private Integer passedTestCases = 0;
    @Builder.Default
    private Integer totalTestCases = 0;

    private Double executionTimeMs;
    private Double memoryUsedMb;

    private String timeComplexity;
    private String spaceComplexity;

    @Column(columnDefinition = "TEXT")
    private String aiFeedback;

    @Builder.Default
    private Integer hintsUsedCount = 0;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime submittedAt;
}
