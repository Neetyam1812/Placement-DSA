package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "aptitude_questions")
public class AptitudeQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String question;

    @Column(nullable = false)
    private String optionA;

    @Column(nullable = false)
    private String optionB;

    @Column(nullable = false)
    private String optionC;

    @Column(nullable = false)
    private String optionD;

    @Column(nullable = false)
    private String correctOption; // A, B, C, or D

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(nullable = false)
    private String category; // Quantitative, Logical, Verbal

    private String subTopic; // Percentage, Series, Syllogism, Reading Comprehension, etc.

    @Column(nullable = false)
    private String difficulty; // Easy, Medium, Hard

    @Builder.Default
    @Column(nullable = false)
    private String provenance = "MANUALLY_CREATED"; // MANUALLY_CREATED, AI_GENERATED, IMPORTED_LICENSED_OR_PERMITTED

    private Integer complexityScore; // 1-3: Easy, 4-6: Medium, 7-10: Hard

    private Integer expectedSolvingTimeSeconds; // Estimated time in seconds

    @Column(columnDefinition = "TEXT")
    private String difficultyReason; // Justification for the difficulty rating

    @Builder.Default
    private String validationStatus = "VALIDATED"; // VALIDATED, PENDING, REJECTED

    @Column(columnDefinition = "TEXT")
    private String normalizedQuestion; // Lowercase, alphanumeric-only text for deduplication

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @PrePersist
    @PreUpdate
    public void populateNormalizedText() {
        if (question != null) {
            this.normalizedQuestion = question.toLowerCase().replaceAll("[^a-z0-9]", "");
        }
        if (complexityScore == null) {
            if ("Easy".equalsIgnoreCase(difficulty)) this.complexityScore = 2;
            else if ("Hard".equalsIgnoreCase(difficulty)) this.complexityScore = 8;
            else this.complexityScore = 5;
        }
        if (expectedSolvingTimeSeconds == null) {
            if ("Easy".equalsIgnoreCase(difficulty)) this.expectedSolvingTimeSeconds = 45;
            else if ("Hard".equalsIgnoreCase(difficulty)) this.expectedSolvingTimeSeconds = 120;
            else this.expectedSolvingTimeSeconds = 75;
        }
        if (provenance == null) {
            this.provenance = "MANUALLY_CREATED";
        }
        if (validationStatus == null) {
            this.validationStatus = "VALIDATED";
        }
    }
}
