package com.placement.dsa.repository;

import com.placement.dsa.entity.UserQuestionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserQuestionHistoryRepository extends JpaRepository<UserQuestionHistory, Long> {
    List<UserQuestionHistory> findByUserId(Long userId);

    @Query("SELECT u.questionId FROM UserQuestionHistory u WHERE u.userId = :userId")
    List<Long> findAttemptedQuestionIdsByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
