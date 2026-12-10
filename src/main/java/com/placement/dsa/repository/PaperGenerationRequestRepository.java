package com.placement.dsa.repository;

import com.placement.dsa.entity.PaperGenerationRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaperGenerationRequestRepository extends JpaRepository<PaperGenerationRequest, Long> {
    List<PaperGenerationRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
}
