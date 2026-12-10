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
@Table(name = "academic_papers", indexes = {
        @Index(name = "idx_paper_published", columnList = "published"),
        @Index(name = "idx_paper_admin_pub", columnList = "published_by_admin"),
        @Index(name = "idx_paper_creator", columnList = "created_by_user_id"),
        @Index(name = "idx_paper_created_at", columnList = "created_at")
})
public class AcademicPaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Builder.Default
    private String institutionName = "DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING";

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private String academicLevel; // Diploma, Undergraduate, Postgraduate, Other

    @Column(nullable = false)
    private String difficulty; // Easy, Medium, Hard

    @Column(nullable = false)
    private String paperType; // Practice Paper, Class Test, Mid-Term, Mock Exam, Assignment, Quiz, Interview Preparation, Question Bank

    private Integer questionCount;

    private Integer totalMarks;

    private Integer durationMinutes;

    @Builder.Default
    private String citationStyle = "IEEE"; // APA, MLA, IEEE, Chicago, Harvard, None

    @Column(columnDefinition = "TEXT")
    private String instructions;

    @Column(columnDefinition = "TEXT")
    private String paperFormatJson; // font, size, line spacing, margins

    @Column(columnDefinition = "TEXT")
    private String referencesText;

    // Structured Academic Paper Fields
    @Column(columnDefinition = "TEXT")
    private String abstractText;

    @Column(columnDefinition = "TEXT")
    private String keywordsJson;

    @Column(columnDefinition = "TEXT")
    private String introduction;

    @Column(columnDefinition = "TEXT")
    private String sectionsJson;

    @Column(columnDefinition = "TEXT")
    private String discussion;

    @Column(columnDefinition = "TEXT")
    private String conclusion;

    @Column(length = 50)
    private String language;

    private Integer wordCount;

    private String validationStatus;

    @Builder.Default
    private boolean answerKeyGenerated = false;

    @Builder.Default
    @Column(name = "published")
    private Boolean published = true;

    @Builder.Default
    @Column(name = "published_by_admin")
    private Boolean publishedByAdmin = false;

    @Column(name = "assigned_to_email")
    private String assignedToEmail;

    public Boolean getPublished() {
        return published == null ? Boolean.TRUE : published;
    }

    public Boolean getPublishedByAdmin() {
        return Boolean.TRUE.equals(publishedByAdmin);
    }

    public boolean isPublished() {
        return Boolean.TRUE.equals(getPublished());
    }

    public boolean isAdminPublished() {
        return Boolean.TRUE.equals(publishedByAdmin);
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @OneToMany(mappedBy = "paper", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("questionNumber ASC")
    @Builder.Default
    private List<PaperQuestion> questions = new ArrayList<>();

    @OneToMany(mappedBy = "paper", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private List<CitationReference> citations = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
