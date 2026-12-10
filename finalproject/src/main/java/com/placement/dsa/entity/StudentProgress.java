package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "student_progress")
public class StudentProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Builder.Default
    private Integer problemsSolved = 0;
    @Builder.Default
    private Integer problemsAttempted = 0;
    @Builder.Default
    private Integer streakDays = 1;
    @Builder.Default
    private Double accuracyPercent = 0.0;
    @Builder.Default
    private Double codingScore = 0.0;
    @Builder.Default
    private Double aptitudeScore = 0.0;
    @Builder.Default
    private Double mockInterviewScore = 0.0;
    @Builder.Default
    private Double placementReadiness = 0.0;

    @Column(columnDefinition = "TEXT")
    private String strongTopics; // JSON or comma separated: Arrays: 90%, Strings: 85%

    @Column(columnDefinition = "TEXT")
    private String weakTopics; // JSON or comma separated: Dynamic Programming, Graphs

    @Column(columnDefinition = "TEXT")
    private String weeklyActivityJson; // Activity distribution per day

    @Column(columnDefinition = "TEXT")
    private String recommendationPlanJson; // 7-day personalized study roadmap

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
