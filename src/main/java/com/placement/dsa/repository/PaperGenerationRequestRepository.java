package com.placement.dsa.repository;

import com.placement.dsa.entity.PaperGenerationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaperGenerationRequestRepository extends JpaRepository<PaperGenerationRequest, Long> {
    List<PaperGenerationRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
}
