package com.placement.dsa.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user_question_history", indexes = {
        @Index(name = "idx_uqh_user_question", columnList = "userId, questionId")
})
public class UserQuestionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long questionId;

    private Long resultId;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime attemptedAt;
}
