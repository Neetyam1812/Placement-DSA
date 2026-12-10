package com.placement.dsa.repository;

import com.placement.dsa.entity.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {

    List<UserActivity> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);

    List<UserActivity> findTop10ByUserUsernameOrderByCreatedAtDesc(String username);

    long countByUserId(Long userId);

    List<UserActivity> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserActivity u WHERE u.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
