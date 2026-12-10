package com.placement.dsa.repository;

import com.placement.dsa.entity.AptitudeQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AptitudeQuestionRepository extends JpaRepository<AptitudeQuestion, Long> {
    List<AptitudeQuestion> findByCompanyId(Long companyId);
    List<AptitudeQuestion> findByCategory(String category);
    List<AptitudeQuestion> findByCategoryAndDifficulty(String category, String difficulty);
    List<AptitudeQuestion> findByDifficultyIgnoreCase(String difficulty);
    List<AptitudeQuestion> findByCategoryAndDifficultyIgnoreCase(String category, String difficulty);

    List<AptitudeQuestion> findByCategoryIgnoreCase(String category);
    List<AptitudeQuestion> findByCategoryIgnoreCaseAndDifficultyIgnoreCase(String category, String difficulty);

    boolean existsByNormalizedQuestion(String normalizedQuestion);
    List<AptitudeQuestion> findByNormalizedQuestion(String normalizedQuestion);

    @Query("SELECT DISTINCT a.category FROM AptitudeQuestion a")
    List<String> findAllCategories();

    @Query("SELECT a FROM AptitudeQuestion a WHERE a.category = :category AND a.id NOT IN :excludedIds")
    List<AptitudeQuestion> findByCategoryAndIdNotIn(@Param("category") String category, @Param("excludedIds") List<Long> excludedIds);

    @Query("SELECT a FROM AptitudeQuestion a WHERE a.category = :category AND a.difficulty = :difficulty AND a.id NOT IN :excludedIds")
    List<AptitudeQuestion> findByCategoryAndDifficultyAndIdNotIn(@Param("category") String category, @Param("difficulty") String difficulty, @Param("excludedIds") List<Long> excludedIds);

    @Query("SELECT a FROM AptitudeQuestion a WHERE a.id NOT IN :excludedIds")
    List<AptitudeQuestion> findAllByIdNotIn(@Param("excludedIds") List<Long> excludedIds);

    @Query(value = "SELECT * FROM aptitude_questions ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AptitudeQuestion> findRandomQuestions(@Param("limit") int limit);

    @Query(value = "SELECT * FROM aptitude_questions WHERE category = :category ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<AptitudeQuestion> findRandomQuestionsByCategory(@Param("category") String category, @Param("limit") int limit);
}
    