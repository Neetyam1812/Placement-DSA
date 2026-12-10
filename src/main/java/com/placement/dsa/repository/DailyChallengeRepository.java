package com.placement.dsa.repository;

import com.placement.dsa.entity.DailyChallenge;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyChallengeRepository extends JpaRepository<DailyChallenge, Long> {
    @EntityGraph(attributePaths = {"problem", "problem.companies"})
    Optional<DailyChallenge> findByChallengeDate(LocalDate challengeDate);

    @EntityGraph(attributePaths = {"problem"})
    Optional<DailyChallenge> findFirstByActiveTrueOrderByChallengeDateDesc();

    @EntityGraph(attributePaths = {"problem", "problem.companies"})
    List<DailyChallenge> findAllByOrderByChallengeDateDesc();
}

