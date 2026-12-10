package com.placement.dsa.repository;

import com.placement.dsa.entity.MockInterview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MockInterviewRepository extends JpaRepository<MockInterview, Long> {
    List<MockInterview> findByUserIdOrderByDateDesc(Long userId);
    List<MockInterview> findByUserIdAndCompanyName(Long userId, String companyName);
    long countByUserId(Long userId);
}
