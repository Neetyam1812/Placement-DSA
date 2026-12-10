package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "aptitude_tests")
public class AptitudeTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String category; // Comprehensive, Quantitative, Logical, Verbal

    @Builder.Default
    private Integer totalQuestions = 20;

    @Builder.Default
    private Integer durationMinutes = 30;

    @Builder.Default
    private String difficulty = "Medium";

    @Column(columnDefinition = "TEXT")
    private String description;
}
