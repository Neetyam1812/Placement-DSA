package com.placement.dsa.repository;

import com.placement.dsa.entity.DailyProblem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DailyProblemRepository extends JpaRepository<DailyProblem, Long> {
    Optional<DailyProblem> findBySlug(String slug);
    List<DailyProblem> findByDifficulty(String difficulty);
    List<DailyProblem> findByDifficultyIgnoreCase(String difficulty);
    List<DailyProblem> findByTopic(String topic);
    List<DailyProblem> findByTopicIgnoreCase(String topic);

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT DISTINCT p FROM DailyProblem p ORDER BY p.id ASC")
    List<DailyProblem> findAllWithCompanies();

    List<DailyProblem> findTop5ByOrderByIdDesc();

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT DISTINCT p FROM DailyProblem p WHERE p.published IS NULL OR p.published = true ORDER BY p.id ASC")
    List<DailyProblem> findPublishedProblems();

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT p FROM DailyProblem p JOIN p.companies c WHERE c.id = :companyId")
    List<DailyProblem> findByCompanyId(@Param("companyId") Long companyId);

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT p FROM DailyProblem p JOIN p.companies c WHERE c.id = :companyId AND (p.published IS NULL OR p.published = true) ORDER BY p.id ASC")
    List<DailyProblem> findPublishedByCompanyId(@Param("companyId") Long companyId);

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT DISTINCT p FROM DailyProblem p WHERE " +
           "(:search IS NULL OR :search = '' OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:difficulty IS NULL OR :difficulty = '' OR UPPER(:difficulty) = 'ALL' OR UPPER(p.difficulty) = UPPER(:difficulty)) AND " +
           "(:topic IS NULL OR :topic = '' OR UPPER(:topic) = 'ALL' OR UPPER(p.topic) = UPPER(:topic)) " +
           "ORDER BY p.id ASC")
    List<DailyProblem> searchProblems(@Param("search") String search,
                                      @Param("difficulty") String difficulty,
                                      @Param("topic") String topic);

    @EntityGraph(attributePaths = {"companies"})
    @Query("SELECT DISTINCT p FROM DailyProblem p WHERE " +
           "(p.published IS NULL OR p.published = true) AND " +
           "(:search IS NULL OR :search = '' OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:difficulty IS NULL OR :difficulty = '' OR UPPER(:difficulty) = 'ALL' OR UPPER(p.difficulty) = UPPER(:difficulty)) AND " +
           "(:topic IS NULL OR :topic = '' OR UPPER(:topic) = 'ALL' OR UPPER(p.topic) = UPPER(:topic)) " +
           "ORDER BY p.id ASC")
    List<DailyProblem> searchPublishedProblems(@Param("search") String search,
                                               @Param("difficulty") String difficulty,
                                               @Param("topic") String topic);

    @Query("SELECT p FROM DailyProblem p WHERE (p.published IS NULL OR p.published = true) AND p.id > :currentId ORDER BY p.id ASC")
    List<DailyProblem> findPublishedProblemsAfter(@Param("currentId") Long currentId);

    @Query("SELECT DISTINCT p.topic FROM DailyProblem p WHERE p.topic IS NOT NULL AND (p.published IS NULL OR p.published = true)")
    List<String> findAllDistinctTopics();
}
