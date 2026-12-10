package com.placement.dsa.repository;

import com.placement.dsa.entity.Submission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    @EntityGraph(attributePaths = {"problem"})
    List<Submission> findByUserIdOrderBySubmittedAtDesc(Long userId);

    List<Submission> findByProblemIdOrderBySubmittedAtDesc(Long problemId);
    List<Submission> findByUserIdAndProblemIdOrderBySubmittedAtDesc(Long userId, Long problemId);
    List<Submission> findTop5ByUserIdAndProblemIdOrderBySubmittedAtDesc(Long userId, Long problemId);

    long countByUserId(Long userId);
    long countByUserIdAndStatus(Long userId, String status);

    @Query("SELECT COUNT(DISTINCT s.problem.id) FROM Submission s WHERE s.user.id = :userId AND UPPER(s.status) = 'ACCEPTED'")
    long countDistinctSolvedProblemsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT s.problem.id) FROM Submission s WHERE s.user.id = :userId")
    long countDistinctAttemptedProblemsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT s.problem.id FROM Submission s WHERE s.user.id = :userId AND UPPER(s.status) = 'ACCEPTED'")
    List<Long> findSolvedProblemIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT s.problem.id FROM Submission s WHERE s.user.id = :userId")
    List<Long> findAttemptedProblemIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT DISTINCT s.problem.id, UPPER(s.status) FROM Submission s WHERE s.user.id = :userId AND s.problem IS NOT NULL")
    List<Object[]> findSubmissionProblemStatusesByUserId(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"problem"})
    List<Submission> findTop10ByUserIdOrderBySubmittedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"problem", "user"})
    List<Submission> findTop10ByOrderBySubmittedAtDesc();
}
