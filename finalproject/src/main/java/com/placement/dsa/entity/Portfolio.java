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
@Table(name = "portfolios")
public class Portfolio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Builder.Default
    private Double dsaScore = 0.0;
    @Builder.Default
    private Double aptitudeScore = 0.0;
    @Builder.Default
    private Double mockInterviewScore = 0.0;
    @Builder.Default
    private Double placementReadinessScore = 0.0;
    
    @Builder.Default
    private String profileStrength = "Intermediate";

    @Column(columnDefinition = "TEXT")
    private String topSkills; // e.g. Arrays, Strings, Trees, Java, Problem Solving

    @Column(columnDefinition = "TEXT")
    private String weakTopics; // e.g. Dynamic Programming, Graphs
    
    @Column(columnDefinition = "TEXT")
    private String resumeSuggestions;

    @Column(columnDefinition = "TEXT")
    private String projectsJson;

    @Column(columnDefinition = "TEXT")
    private String certificationsJson;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
