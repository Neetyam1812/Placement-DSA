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
@Table(name = "citation_references")
public class CitationReference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paper_id", nullable = false)
    @JsonIgnore
    private AcademicPaper paper;

    private Integer citationNumber;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String citationText;

    private String sourceUrl;

    private String verificationStatus; // Verified, AI-Suggested (Requires Verification)
}
