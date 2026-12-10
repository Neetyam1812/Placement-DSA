package com.placement.dsa.repository;

import com.placement.dsa.entity.MockInterview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MockInterviewRepository extends JpaRepository<MockInterview, Long> {
    List<MockInterview> findByUserIdOrderByDateDesc(Long userId);
    List<MockInterview> findByUserIdAndCompanyName(Long userId, String companyName);
    long countByUserId(Long userId);
}
