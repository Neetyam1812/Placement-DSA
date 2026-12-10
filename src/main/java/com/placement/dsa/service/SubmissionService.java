package com.placement.dsa.service;

import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.entity.Submission;
import com.placement.dsa.entity.User;

import java.util.List;

public interface SubmissionService {
    CodeExecutionResponse submitSolution(CodeExecutionRequest request, User user);
    List<Submission> getUserSubmissions(Long userId);
    List<Submission> getProblemSubmissions(Long problemId);
    List<Submission> getUserProblemSubmissions(Long userId, Long problemId);
    long countUserSolvedProblems(Long userId);
    java.util.Set<Long> getSolvedProblemIds(Long userId);
    java.util.Set<Long> getAttemptedProblemIds(Long userId);
    java.util.Map<String, java.util.Set<Long>> getUserProblemStatusSets(Long userId);
}
