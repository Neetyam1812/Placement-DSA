package com.placement.dsa.repository;

import com.placement.dsa.entity.AcademicPaper;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcademicPaperRepository extends JpaRepository<AcademicPaper, Long> {
    @EntityGraph(attributePaths = {"createdBy"})
    List<AcademicPaper> findByCreatedByIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"createdBy"})
    List<AcademicPaper> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT p FROM AcademicPaper p LEFT JOIN p.createdBy cb " +
           "WHERE (cb IS NOT NULL AND cb.id = :userId) " +
           "OR (p.publishedByAdmin = true AND (p.published IS NULL OR p.published = true) " +
           "AND (p.assignedToEmail IS NULL OR TRIM(p.assignedToEmail) = '' " +
           "OR (:email IS NOT NULL AND LOWER(p.assignedToEmail) = LOWER(:email)))) " +
           "ORDER BY p.createdAt DESC")
    List<AcademicPaper> findVisiblePapersForUser(@Param("userId") Long userId, @Param("email") String email);

    @EntityGraph(attributePaths = {"createdBy"})
    @Query("SELECT p FROM AcademicPaper p WHERE p.publishedByAdmin = true AND (p.published IS NULL OR p.published = true) " +
           "AND (p.assignedToEmail IS NULL OR TRIM(p.assignedToEmail) = '') ORDER BY p.createdAt DESC")
    List<AcademicPaper> findAllPublicAdminPapers();

    @Query("SELECT p FROM AcademicPaper p WHERE " +
           "(:search IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.subject) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(p.topic) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:difficulty IS NULL OR p.difficulty = :difficulty) AND " +
           "(:academicLevel IS NULL OR p.academicLevel = :academicLevel)")
    List<AcademicPaper> searchPapers(@Param("search") String search,
                                     @Param("difficulty") String difficulty,
                                     @Param("academicLevel") String academicLevel);

    long countByCreatedById(Long userId);
}
