package com.placement.dsa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "paper_questions")
public class PaperQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paper_id", nullable = false)
    @JsonIgnore
    private AcademicPaper paper;

    private String sectionName; // SECTION A — MCQ, SECTION B — SHORT ANSWER, SECTION C — PROBLEM SOLVING

    private Integer questionNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String questionText;

    @Column(nullable = false)
    private String questionType; // MCQ, Short Answer, Long Answer, True/False, Fill in the Blank, Coding Question, Numerical Problem, Case Study

    private Integer marks;

    private String difficulty; // Easy, Medium, Hard

    @Column(columnDefinition = "TEXT")
    private String optionsJson; // For MCQs: ["Option A", "Option B", "Option C", "Option D"]

    @Column(columnDefinition = "TEXT")
    private String correctAnswer;

    @Column(columnDefinition = "TEXT")
    private String explanation; // Answer key explanation & marking scheme
}
