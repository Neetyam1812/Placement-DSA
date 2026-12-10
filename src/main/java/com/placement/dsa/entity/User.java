package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    private String fullName;

    private String college;

    private String degree;

    private Integer graduationYear;

    @Builder.Default
    private String preferredLanguage = "Java";

    @Column(length = 500)
    private String bio;

    @Column(name = "target_role", length = 100)
    private String targetRole;

    @Column(name = "github_url", length = 255)
    private String githubUrl;

    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;

    @Column(length = 120)
    private String designation;

    @Builder.Default
    @Column(name = "daily_problem_goal")
    private Integer dailyProblemGoal = 2;

    @Builder.Default
    @Column(name = "default_difficulty", length = 20)
    private String defaultDifficulty = "Medium";

    @Builder.Default
    @Column(name = "email_notifications")
    private Boolean emailNotifications = true;

    @Builder.Default
    @Column(name = "portfolio_public")
    private Boolean portfolioPublic = true;

    @Builder.Default
    private Integer streak = 1;

    @Builder.Default
    private Integer xp = 100;

    @Builder.Default
    private boolean enabled = true;

    @Builder.Default
    @Column(name = "email_verified")
    private boolean emailVerified = false;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}
