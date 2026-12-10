package com.placement.dsa.repository;

import com.placement.dsa.entity.PaperQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaperQuestionRepository extends JpaRepository<PaperQuestion, Long> {
    List<PaperQuestion> findByPaperIdOrderByQuestionNumberAsc(Long paperId);
    Optional<PaperQuestion> findByPaperIdAndQuestionNumber(Long paperId, Integer questionNumber);
    void deleteByPaperId(Long paperId);
}
