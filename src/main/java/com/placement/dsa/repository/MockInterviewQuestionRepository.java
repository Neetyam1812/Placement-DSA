package com.placement.dsa.repository;

import com.placement.dsa.entity.MockInterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MockInterviewQuestionRepository extends JpaRepository<MockInterviewQuestion, Long> {
    List<MockInterviewQuestion> findByMockInterviewIdOrderByQuestionNumberAsc(Long mockInterviewId);
}
