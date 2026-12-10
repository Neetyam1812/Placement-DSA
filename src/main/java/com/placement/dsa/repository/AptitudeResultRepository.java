package com.placement.dsa.repository;

import com.placement.dsa.entity.AptitudeResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AptitudeResultRepository extends JpaRepository<AptitudeResult, Long> {
    List<AptitudeResult> findByUserIdOrderByCompletedAtDesc(Long userId);
    List<AptitudeResult> findByUserIdOrderByStartTimeDesc(Long userId);
    java.util.Optional<AptitudeResult> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
}
