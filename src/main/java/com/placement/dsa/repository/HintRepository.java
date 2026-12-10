package com.placement.dsa.repository;

import com.placement.dsa.entity.Hint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HintRepository extends JpaRepository<Hint, Long> {
    List<Hint> findByProblemIdOrderByHintNumberAsc(Long problemId);
    Optional<Hint> findByProblemIdAndHintNumber(Long problemId, Integer hintNumber);
}
