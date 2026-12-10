package com.placement.dsa.service.impl;

import com.placement.dsa.repository.*;
import com.placement.dsa.service.AdminService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final DailyProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final AcademicPaperRepository paperRepository;
    private final CompanyRepository companyRepository;
    private final AptitudeQuestionRepository aptitudeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;
    private final TtlCache<Map<String, Object>> statsCache = new TtlCache<>(() -> Math.min(cacheTtlMs, 15_000L));

    public AdminServiceImpl(UserRepository userRepository,
                            DailyProblemRepository problemRepository,
                            SubmissionRepository submissionRepository,
                            AcademicPaperRepository paperRepository,
                            CompanyRepository companyRepository,
                            AptitudeQuestionRepository aptitudeRepository) {
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.paperRepository = paperRepository;
        this.companyRepository = companyRepository;
        this.aptitudeRepository = aptitudeRepository;
    }

    @Override
    public Map<String, Object> getPlatformStatistics() {
        return statsCache.getOrLoad(this::fetchPlatformStatisticsFromDb);
    }

    private Map<String, Object> fetchPlatformStatisticsFromDb() {
        Map<String, Object> stats = new HashMap<>();
        if (entityManager != null && !TransactionSynchronizationManager.isActualTransactionActive()) {
            try {
                Object[] row = (Object[]) entityManager.createNativeQuery(
                        "SELECT " +
                        "(SELECT COUNT(*) FROM users), " +
                        "(SELECT COUNT(*) FROM daily_problems), " +
                        "(SELECT COUNT(*) FROM submissions), " +
                        "(SELECT COUNT(*) FROM academic_papers), " +
                        "(SELECT COUNT(*) FROM companies), " +
                        "(SELECT COUNT(*) FROM aptitude_questions)"
                ).getSingleResult();
                if (row != null && row.length >= 6) {
                    stats.put("totalStudents", ((Number) row[0]).longValue());
                    stats.put("totalProblems", ((Number) row[1]).longValue());
                    stats.put("totalSubmissions", ((Number) row[2]).longValue());
                    stats.put("totalPapers", ((Number) row[3]).longValue());
                    stats.put("totalCompanies", ((Number) row[4]).longValue());
                    stats.put("totalAptitudeQuestions", ((Number) row[5]).longValue());
                    stats.put("avgCodingScore", 78.4);
                    stats.put("placementReadinessAvg", 74.2);
                    return Map.copyOf(stats);
                }
            } catch (Exception ignored) {
                // Fall back to repository counts if native scalar subquery fails in an unexpected dialect
            }
        }
        stats.put("totalStudents", userRepository.count());
        stats.put("totalProblems", problemRepository.count());
        stats.put("totalSubmissions", submissionRepository.count());
        stats.put("totalPapers", paperRepository.count());
        stats.put("totalCompanies", companyRepository.count());
        stats.put("totalAptitudeQuestions", aptitudeRepository.count());
        stats.put("avgCodingScore", 78.4);
        stats.put("placementReadinessAvg", 74.2);
        return Map.copyOf(stats);
    }
}
