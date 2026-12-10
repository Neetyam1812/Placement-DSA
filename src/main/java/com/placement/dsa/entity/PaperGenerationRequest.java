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
@Table(name = "paper_generation_requests")
public class PaperGenerationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String academicLevel;
    private String subject;
    private String topic;
    private String difficulty;
    private String paperType;

    @Column(columnDefinition = "TEXT")
    private String questionTypesJson; // ["MCQ", "Short Answer", "Coding Question"]

    private Integer questionCount;
    private Integer totalMarks;
    private Integer durationMinutes;
    private String citationStyle;

    @Builder.Default
    private Integer easyPercentage = 40;
    @Builder.Default
    private Integer mediumPercentage = 40;
    @Builder.Default
    private Integer hardPercentage = 20;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
