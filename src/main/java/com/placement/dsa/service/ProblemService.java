package com.placement.dsa.service;

import com.placement.dsa.entity.DailyProblem;

import java.util.List;
import java.util.Optional;

public interface ProblemService {
    List<DailyProblem> getAllProblems();
    List<DailyProblem> getPublishedProblems();
    List<DailyProblem> getRecentProblems(int limit);
    List<DailyProblem> searchProblems(String search, String difficulty, String topic);
    List<DailyProblem> searchPublishedProblems(String search, String difficulty, String topic);
    Optional<DailyProblem> getProblemById(Long id);
    Optional<DailyProblem> getProblemBySlug(String slug);
    List<DailyProblem> getProblemsByCompanyId(Long companyId);
    List<DailyProblem> getPublishedProblemsByCompanyId(Long companyId);
    Optional<DailyProblem> getNextPublishedProblem(Long currentProblemId, Long userId);
    List<String> getAllTopics();
    DailyProblem createOrUpdateProblem(DailyProblem problem);
    DailyProblem togglePublishStatus(Long id);
    void deleteProblem(Long id);
}
