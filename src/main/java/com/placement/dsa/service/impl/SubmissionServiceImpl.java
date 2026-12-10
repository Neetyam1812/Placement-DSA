package com.placement.dsa.service.impl;

import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.CodeExecutionService;
import com.placement.dsa.service.SubmissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final DailyProblemRepository problemRepository;
    private final StudentProgressRepository progressRepository;
    private final PortfolioRepository portfolioRepository;
    private final CodeExecutionService codeExecutionService;
    private final com.placement.dsa.service.ActivityService activityService;

    public SubmissionServiceImpl(SubmissionRepository submissionRepository,
                                 DailyProblemRepository problemRepository,
                                 StudentProgressRepository progressRepository,
                                 PortfolioRepository portfolioRepository,
                                 CodeExecutionService codeExecutionService,
                                 com.placement.dsa.service.ActivityService activityService) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.progressRepository = progressRepository;
        this.portfolioRepository = portfolioRepository;
        this.codeExecutionService = codeExecutionService;
        this.activityService = activityService;
    }

    @Override
    @Transactional
    public CodeExecutionResponse submitSolution(CodeExecutionRequest request, User user) {
        DailyProblem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + request.getProblemId()));

        CodeExecutionResponse response = codeExecutionService.executeCode(request);

        Submission submission = Submission.builder()
                .problem(problem)
                .user(user)
                .code(request.getCode())
                .language(request.getLanguage() != null ? request.getLanguage() : "Java")
                .status(response.getStatus())
                .passedTestCases(response.getPassedTestCases())
                .totalTestCases(response.getTotalTestCases())
                .executionTimeMs(response.getExecutionTimeMs())
                .memoryUsedMb(response.getMemoryUsedMb())
                .timeComplexity(response.getTimeComplexity())
                .spaceComplexity(response.getSpaceComplexity())
                .aiFeedback(response.getAiFeedback())
                .hintsUsedCount(0)
                .build();

        Submission savedSubmission = submissionRepository.save(submission);
        response.setSubmissionSaved(true);

        // Update StudentProgress and Portfolio
        if (user != null) {
            updateProgressOnSubmission(user, response.getStatus());

            // Track Real Activity in DB
            String pTitle = problem.getTitle() != null ? problem.getTitle() : "DSA Problem";
            boolean isAccepted = "ACCEPTED".equalsIgnoreCase(response.getStatus());
            String title = (isAccepted ? "Solved Problem: " : "Attempted Problem: ") + pTitle;
            String desc = (submission.getLanguage() != null ? submission.getLanguage() : "Java") + " • " +
                    response.getStatus() + " (" + response.getPassedTestCases() + "/" + response.getTotalTestCases() + " Test Cases Passed)";
            String icon = isAccepted ? "bi-check2-circle" : "bi-code-slash";
            activityService.recordActivity(user, "CODE_SUBMISSION", title, desc, icon, response.getStatus(), savedSubmission.getId());
        }

        if ("ACCEPTED".equalsIgnoreCase(response.getStatus())) {
            findNextPublishedProblem(problem.getId(), user != null ? user.getId() : null).ifPresent(next -> {
                response.setNextProblemId(next.getId());
                response.setNextProblemTitle(next.getTitle());
            });
        }

        return response;
    }

    private java.util.Optional<DailyProblem> findNextPublishedProblem(Long currentProblemId, Long userId) {
        List<DailyProblem> published = problemRepository.findPublishedProblems();
        if (published.isEmpty()) {
            return java.util.Optional.empty();
        }
        java.util.Set<Long> solvedIds = userId != null
                ? new java.util.HashSet<>(submissionRepository.findSolvedProblemIdsByUserId(userId))
                : java.util.Collections.emptySet();

        return published.stream()
                .filter(p -> !p.getId().equals(currentProblemId))
                .filter(p -> p.getId() > currentProblemId && !solvedIds.contains(p.getId()))
                .findFirst()
                .or(() -> published.stream()
                        .filter(p -> p.getId() > currentProblemId)
                        .findFirst())
                .or(() -> published.stream()
                        .filter(p -> !p.getId().equals(currentProblemId) && !solvedIds.contains(p.getId()))
                        .findFirst());
    }

    private void updateProgressOnSubmission(User user, String status) {
        StudentProgress progress = progressRepository.findByUserId(user.getId())
                .orElse(StudentProgress.builder().user(user).build());

        long totalSubs = submissionRepository.countByUserId(user.getId());
        long solvedCount = submissionRepository.countDistinctSolvedProblemsByUserId(user.getId());

        progress.setProblemsAttempted((int) totalSubs);
        progress.setProblemsSolved((int) solvedCount);
        double accuracy = totalSubs > 0 ? ((double) solvedCount / totalSubs) * 100.0 : 0.0;
        progress.setAccuracyPercent(Math.round(accuracy * 10.0) / 10.0);

        double codingScore = solvedCount == 0 ? 0.0 : Math.min(100.0, solvedCount * 5.0 + accuracy * 0.25);
        progress.setCodingScore(Math.round(codingScore * 10.0) / 10.0);

        double aptScore = progress.getAptitudeScore() != null ? progress.getAptitudeScore() : 0.0;
        double mockScore = progress.getMockInterviewScore() != null ? progress.getMockInterviewScore() : 0.0;
        double readiness = (codingScore * 0.5) + (aptScore * 0.3) + (mockScore * 0.2);
        progress.setPlacementReadiness(Math.round(readiness * 10.0) / 10.0);

        progressRepository.save(progress);

        // Update portfolio
        Portfolio portfolio = portfolioRepository.findByUserId(user.getId()).orElse(null);
        if (portfolio != null) {
            portfolio.setDsaScore(codingScore);
            portfolio.setPlacementReadinessScore(progress.getPlacementReadiness());
            portfolio.setProfileStrength(readiness >= 75 ? "Advanced / Placement Ready" : (readiness >= 50 ? "Intermediate" : "Developing"));
            portfolioRepository.save(portfolio);
        }
    }

    @Override
    public List<Submission> getUserSubmissions(Long userId) {
        return submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId);
    }

    @Override
    public List<Submission> getProblemSubmissions(Long problemId) {
        return submissionRepository.findByProblemIdOrderBySubmittedAtDesc(problemId);
    }

    @Override
    public List<Submission> getUserProblemSubmissions(Long userId, Long problemId) {
        if (userId == null) {
            return List.of();
        }
        return submissionRepository.findTop5ByUserIdAndProblemIdOrderBySubmittedAtDesc(userId, problemId);
    }

    @Override
    public long countUserSolvedProblems(Long userId) {
        return submissionRepository.countDistinctSolvedProblemsByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Set<Long> getSolvedProblemIds(Long userId) {
        if (userId == null) {
            return java.util.Set.of();
        }
        return new java.util.HashSet<>(submissionRepository.findSolvedProblemIdsByUserId(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Set<Long> getAttemptedProblemIds(Long userId) {
        if (userId == null) {
            return java.util.Set.of();
        }
        return new java.util.HashSet<>(submissionRepository.findAttemptedProblemIdsByUserId(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public java.util.Map<String, java.util.Set<Long>> getUserProblemStatusSets(Long userId) {
        java.util.Set<Long> solvedIds = new java.util.HashSet<>();
        java.util.Set<Long> attemptedIds = new java.util.HashSet<>();
        if (userId != null) {
            for (Object[] row : submissionRepository.findSubmissionProblemStatusesByUserId(userId)) {
                if (row == null || row.length < 2 || row[0] == null) {
                    continue;
                }
                Long problemId = ((Number) row[0]).longValue();
                attemptedIds.add(problemId);
                if ("ACCEPTED".equalsIgnoreCase(String.valueOf(row[1]))) {
                    solvedIds.add(problemId);
                }
            }
        }
        return java.util.Map.of("solved", solvedIds, "attempted", attemptedIds);
    }
}
