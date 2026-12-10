package com.placement.dsa.repository;

import com.placement.dsa.entity.CitationReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CitationReferenceRepository extends JpaRepository<CitationReference, Long> {
    List<CitationReference> findByPaperIdOrderByCitationNumberAsc(Long paperId);
}
