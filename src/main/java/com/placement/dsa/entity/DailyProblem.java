package com.placement.dsa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "daily_problems", indexes = {
        @Index(name = "idx_problem_published", columnList = "published"),
        @Index(name = "idx_problem_difficulty", columnList = "difficulty"),
        @Index(name = "idx_problem_topic", columnList = "topic")
})
public class DailyProblem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String slug;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(nullable = false)
    private String difficulty; // Easy, Medium, Hard

    private String topic; // Arrays, Strings, Trees, Dynamic Programming, etc.

    @Column(columnDefinition = "TEXT")
    private String constraints;

    @Column(columnDefinition = "TEXT")
    private String inputFormat;

    @Column(columnDefinition = "TEXT")
    private String outputFormat;

    @Column(columnDefinition = "TEXT")
    private String sampleInput;

    @Column(columnDefinition = "TEXT")
    private String sampleOutput;

    @Column(columnDefinition = "TEXT")
    private String examples; // Store JSON string or formatted HTML/markdown

    @Column(columnDefinition = "TEXT")
    private String starterCodeJava;

    @Column(columnDefinition = "TEXT")
    private String starterCodePython;

    @Column(columnDefinition = "TEXT")
    private String starterCodeCpp;

    @Column(columnDefinition = "TEXT")
    private String starterCodeC;

    private String expectedTimeComplexity; // O(n), O(n log n), etc.

    private String expectedSpaceComplexity; // O(1), O(n), etc.

    @Column(columnDefinition = "TEXT")
    private String solutionApproach;

    @Column(columnDefinition = "TEXT")
    private String solutionCodeJava;

    @Column(columnDefinition = "TEXT")
    private String solutionCodePython;

    @Column(columnDefinition = "TEXT")
    private String solutionCodeCpp;

    @Column(columnDefinition = "TEXT")
    private String solutionCodeC;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    // Provenance & Source Metadata (Rule 3 & Rule 6)
    @Enumerated(EnumType.STRING)
    @Column(name = "source_type")
    @Builder.Default
    private SourceType sourceType = SourceType.COMMUNITY_REPORTED;

    @Column(name = "source_name")
    private String sourceName;

    @Column(name = "source_url", length = 512)
    private String sourceUrl;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "role_name")
    private String roleName;

    @Column(name = "reported_year")
    private Integer reportedYear;

    @Column(name = "verification_status")
    private String verificationStatus;

    @Builder.Default
    @Column(name = "published")
    private Boolean published = true;

    public Boolean getPublished() {
        return published == null ? Boolean.TRUE : published;
    }

    public boolean isPublished() {
        return Boolean.TRUE.equals(getPublished());
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = DifficultyLevel.normalize(difficulty);
    }

    public DifficultyLevel getDifficultyLevel() {
        return DifficultyLevel.from(this.difficulty);
    }

    public void setDifficultyLevel(DifficultyLevel level) {
        this.difficulty = level != null ? level.getDisplayName() : "Medium";
    }


    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "problem_company_mapping",
            joinColumns = @JoinColumn(name = "problem_id"),
            inverseJoinColumns = @JoinColumn(name = "company_id")
    )
    @Builder.Default
    private Set<Company> companies = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "problem_tag_mapping",
            joinColumns = @JoinColumn(name = "problem_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<ProblemTag> tags = new HashSet<>();

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("hintNumber ASC")
    @Builder.Default
    @JsonIgnore
    private List<Hint> hints = new ArrayList<>();

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<TestCase> testCases = new ArrayList<>();
}
