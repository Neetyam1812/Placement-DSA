package com.placement.dsa.repository;

import com.placement.dsa.entity.CitationReference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitationReferenceRepository extends JpaRepository<CitationReference, Long> {
    List<CitationReference> findByPaperIdOrderByCitationNumberAsc(Long paperId);
}
