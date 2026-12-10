package com.placement.dsa.service.impl;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.DifficultyLevel;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.service.ProblemService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;

@Service
public class ProblemServiceImpl implements ProblemService {

    private final DailyProblemRepository problemRepository;
    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;

    private final TtlCache<List<DailyProblem>> allProblemsCache = new TtlCache<>(() -> cacheTtlMs);
    private final TtlCache<List<DailyProblem>> publishedProblemsCache = new TtlCache<>(() -> cacheTtlMs);
    private final TtlCache<List<String>> topicsCache = new TtlCache<>(() -> cacheTtlMs);

    public ProblemServiceImpl(DailyProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Override
    public List<DailyProblem> getAllProblems() {
        return allProblemsCache.getOrLoad(() -> List.copyOf(problemRepository.findAllWithCompanies()));
    }

    @Override
    public List<DailyProblem> getPublishedProblems() {
        return publishedProblemsCache.getOrLoad(() -> List.copyOf(problemRepository.findPublishedProblems()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyProblem> getRecentProblems(int limit) {
        int safeLimit = Math.max(1, limit);
        if (safeLimit <= 5) {
            return problemRepository.findTop5ByOrderByIdDesc();
        }
        return getAllProblems().stream()
                .sorted((a, b) -> Long.compare(b.getId() != null ? b.getId() : 0, a.getId() != null ? a.getId() : 0))
                .limit(safeLimit)
                .toList();
    }

    @Override
    public List<DailyProblem> searchProblems(String search, String difficulty, String topic) {
        String s = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String d = (difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty))
                ? DifficultyLevel.normalize(difficulty) : null;
        String t = (topic != null && !topic.trim().isEmpty() && !"ALL".equalsIgnoreCase(topic)) ? topic.trim() : null;
        if (s == null && d == null && t == null) {
            return getAllProblems();
        }
        return problemRepository.searchProblems(s, d, t);
    }

    @Override
    public List<DailyProblem> searchPublishedProblems(String search, String difficulty, String topic) {
        String s = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String d = (difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty))
                ? DifficultyLevel.normalize(difficulty) : null;
        String t = (topic != null && !topic.trim().isEmpty() && !"ALL".equalsIgnoreCase(topic)) ? topic.trim() : null;
        if (s == null && d == null && t == null) {
            return getPublishedProblems();
        }
        return problemRepository.searchPublishedProblems(s, d, t);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DailyProblem> getProblemById(Long id) {
        return problemRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DailyProblem> getProblemBySlug(String slug) {
        return problemRepository.findBySlug(slug);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyProblem> getProblemsByCompanyId(Long companyId) {
        return problemRepository.findByCompanyId(companyId);
    }

    @Override
    public List<DailyProblem> getPublishedProblemsByCompanyId(Long companyId) {
        if (companyId == null) {
            return List.of();
        }
        if (cacheTtlMs > 0L && !TransactionSynchronizationManager.isActualTransactionActive()) {
            return getPublishedProblems().stream()
                    .filter(p -> p.getCompanies() != null && p.getCompanies().stream()
                            .anyMatch(c -> c.getId() != null && c.getId().equals(companyId)))
                    .toList();
        }
        return problemRepository.findPublishedByCompanyId(companyId);
    }

    @Override
    public Optional<DailyProblem> getNextPublishedProblem(Long currentProblemId, Long userId) {
        List<DailyProblem> published = getPublishedProblems();
        if (published.isEmpty()) {
            return Optional.empty();
        }
        return published.stream()
                .filter(p -> p.getId() > currentProblemId)
                .findFirst()
                .or(() -> published.stream()
                        .filter(p -> !p.getId().equals(currentProblemId))
                        .findFirst());
    }

    @Override
    public List<String> getAllTopics() {
        return topicsCache.getOrLoad(() -> List.copyOf(problemRepository.findAllDistinctTopics()));
    }

    @Override
    @Transactional
    public DailyProblem createOrUpdateProblem(DailyProblem problem) {
        if (problem.getId() != null) {
            DailyProblem existing = problemRepository.findById(problem.getId()).orElse(null);
            if (existing != null) {
                existing.setTitle(problem.getTitle());
                existing.setDescription(problem.getDescription());
                existing.setDifficulty(DifficultyLevel.normalize(problem.getDifficulty()));
                existing.setTopic(problem.getTopic());
                if (problem.getConstraints() != null) existing.setConstraints(problem.getConstraints());
                if (problem.getSampleInput() != null) existing.setSampleInput(problem.getSampleInput());
                if (problem.getSampleOutput() != null) existing.setSampleOutput(problem.getSampleOutput());
                if (problem.getStarterCodeJava() != null && !problem.getStarterCodeJava().isBlank()) existing.setStarterCodeJava(problem.getStarterCodeJava());
                if (problem.getStarterCodePython() != null && !problem.getStarterCodePython().isBlank()) existing.setStarterCodePython(problem.getStarterCodePython());
                if (problem.getStarterCodeCpp() != null && !problem.getStarterCodeCpp().isBlank()) existing.setStarterCodeCpp(problem.getStarterCodeCpp());
                if (problem.getStarterCodeC() != null && !problem.getStarterCodeC().isBlank()) existing.setStarterCodeC(problem.getStarterCodeC());
                if (problem.getSolutionApproach() != null && !problem.getSolutionApproach().isBlank()) existing.setSolutionApproach(problem.getSolutionApproach());
                if (problem.getSolutionCodeJava() != null && !problem.getSolutionCodeJava().isBlank()) existing.setSolutionCodeJava(problem.getSolutionCodeJava());
                if (problem.getSolutionCodePython() != null && !problem.getSolutionCodePython().isBlank()) existing.setSolutionCodePython(problem.getSolutionCodePython());
                if (problem.getSolutionCodeCpp() != null && !problem.getSolutionCodeCpp().isBlank()) existing.setSolutionCodeCpp(problem.getSolutionCodeCpp());
                if (problem.getSolutionCodeC() != null && !problem.getSolutionCodeC().isBlank()) existing.setSolutionCodeC(problem.getSolutionCodeC());
                if (problem.getExpectedTimeComplexity() != null) existing.setExpectedTimeComplexity(problem.getExpectedTimeComplexity());
                if (problem.getExpectedSpaceComplexity() != null) existing.setExpectedSpaceComplexity(problem.getExpectedSpaceComplexity());
                if (problem.getPublished() != null) existing.setPublished(problem.getPublished());
                DailyProblem saved = problemRepository.save(existing);
                invalidateAllCaches();
                return saved;
            }
        }
        if (problem.getDifficulty() != null) {
            problem.setDifficulty(DifficultyLevel.normalize(problem.getDifficulty()));
        }
        if (problem.getSlug() == null || problem.getSlug().isBlank()) {
            if (problem.getTitle() != null) {
                problem.setSlug(problem.getTitle().toLowerCase().replaceAll("[^a-z0-9]+", "-"));
            }
        }
        if (problem.getPublished() == null) {
            problem.setPublished(true);
        }
        if (problem.getVerificationStatus() == null || problem.getVerificationStatus().isBlank()) {
            problem.setVerificationStatus("FACULTY_CURATED");
        }
        if (problem.getSourceName() == null || problem.getSourceName().isBlank()) {
            problem.setSourceName("Placement DSA Curriculum");
        }
        DailyProblem saved = problemRepository.save(problem);
        invalidateAllCaches();
        return saved;
    }

    @Override
    @Transactional
    public DailyProblem togglePublishStatus(Long id) {
        DailyProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + id));
        problem.setPublished(!problem.isPublished());
        DailyProblem saved = problemRepository.save(problem);
        invalidateAllCaches();
        return saved;
    }

    @Override
    @Transactional
    public void deleteProblem(Long id) {
        problemRepository.deleteById(id);
        invalidateAllCaches();
    }

    private void invalidateAllCaches() {
        allProblemsCache.invalidate();
        publishedProblemsCache.invalidate();
        topicsCache.invalidate();
    }
}
