package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "companies")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String slug;

    private String logoUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String preparationLevel; // High, Very High, Medium

    @Column(columnDefinition = "TEXT")
    private String importantTopics; // e.g. Arrays, Trees, Dynamic Programming

    @Builder.Default
    private Integer practiceCount = 20;

    @Column(columnDefinition = "TEXT")
    private String roadmapJson;
}
