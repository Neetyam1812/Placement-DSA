package com.placement.dsa.repository;

import com.placement.dsa.entity.AptitudeTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AptitudeTestRepository extends JpaRepository<AptitudeTest, Long> {
    List<AptitudeTest> findByCategory(String category);
}
