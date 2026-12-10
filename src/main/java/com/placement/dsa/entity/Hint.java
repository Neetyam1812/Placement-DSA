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
@Table(name = "hints")
public class Hint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    @JsonIgnore
    private DailyProblem problem;

    @Column(nullable = false)
    private Integer hintNumber; // 1, 2, 3, 4, 5

    @Column(nullable = false)
    private String hintType; // Understand the Problem, Think About Approach, Choose Data Structure, Improve Approach, Pseudocode

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;
}
