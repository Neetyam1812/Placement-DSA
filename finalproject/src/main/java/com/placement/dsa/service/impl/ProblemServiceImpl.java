package com.placement.dsa.service.impl;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.DifficultyLevel;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.service.ProblemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProblemServiceImpl implements ProblemService {

    private final DailyProblemRepository problemRepository;

    public ProblemServiceImpl(DailyProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Override
    public List<DailyProblem> getAllProblems() {
        return problemRepository.findAll();
    }

    @Override
    public List<DailyProblem> getPublishedProblems() {
        return problemRepository.findPublishedProblems();
    }

    @Override
    public List<DailyProblem> searchProblems(String search, String difficulty, String topic) {
        String s = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String d = (difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty)) 
                ? DifficultyLevel.normalize(difficulty) : null;
        String t = (topic != null && !topic.trim().isEmpty() && !"ALL".equalsIgnoreCase(topic)) ? topic.trim() : null;

        return problemRepository.searchProblems(s, d, t);
    }

    @Override
    public List<DailyProblem> searchPublishedProblems(String search, String difficulty, String topic) {
        String s = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String d = (difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty))
                ? DifficultyLevel.normalize(difficulty) : null;
        String t = (topic != null && !topic.trim().isEmpty() && !"ALL".equalsIgnoreCase(topic)) ? topic.trim() : null;

        return problemRepository.searchPublishedProblems(s, d, t);
    }

    @Override
    public Optional<DailyProblem> getProblemById(Long id) {
        return problemRepository.findById(id);
    }

    @Override
    public Optional<DailyProblem> getProblemBySlug(String slug) {
        return problemRepository.findBySlug(slug);
    }

    @Override
    public List<DailyProblem> getProblemsByCompanyId(Long companyId) {
        return problemRepository.findByCompanyId(companyId);
    }

    @Override
    public List<DailyProblem> getPublishedProblemsByCompanyId(Long companyId) {
        return problemRepository.findPublishedByCompanyId(companyId);
    }

    @Override
    public Optional<DailyProblem> getNextPublishedProblem(Long currentProblemId, Long userId) {
        List<DailyProblem> published = problemRepository.findPublishedProblems();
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
        return problemRepository.findAllDistinctTopics();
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
                return problemRepository.save(existing);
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
        return problemRepository.save(problem);
    }

    @Override
    @Transactional
    public DailyProblem togglePublishStatus(Long id) {
        DailyProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + id));
        problem.setPublished(!problem.isPublished());
        return problemRepository.save(problem);
    }

    @Override
    @Transactional
    public void deleteProblem(Long id) {
        problemRepository.deleteById(id);
    }
}
