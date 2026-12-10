package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "badges")
public class Badge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    private String icon; // Bootstrap icon class or emoji

    private String category; // STREAK, PROBLEMS, TOPIC, SPEED

    private Integer requiredCount;
}
