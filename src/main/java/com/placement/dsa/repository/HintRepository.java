package com.placement.dsa.repository;

import com.placement.dsa.entity.Hint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HintRepository extends JpaRepository<Hint, Long> {
    List<Hint> findByProblemIdOrderByHintNumberAsc(Long problemId);
    Optional<Hint> findByProblemIdAndHintNumber(Long problemId, Integer hintNumber);
}
