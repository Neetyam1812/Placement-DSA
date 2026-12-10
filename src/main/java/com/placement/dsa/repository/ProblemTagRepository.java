package com.placement.dsa.repository;

import com.placement.dsa.entity.ProblemTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProblemTagRepository extends JpaRepository<ProblemTag, Long> {
    Optional<ProblemTag> findByName(String name);
}
