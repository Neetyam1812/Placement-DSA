package com.placement.dsa.service;

import com.placement.dsa.dto.AptitudeResultDto;
import com.placement.dsa.dto.AptitudeSubmissionDto;
import com.placement.dsa.entity.AptitudeQuestion;
import com.placement.dsa.entity.AptitudeResult;
import com.placement.dsa.entity.AptitudeTest;
import com.placement.dsa.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface AptitudeService {
    List<AptitudeQuestion> getAllQuestions();
    long countAllQuestions();
    AptitudeQuestion saveQuestion(AptitudeQuestion question);
    List<AptitudeQuestion> getQuestionsByCategory(String category);
    List<AptitudeQuestion> getTestQuestions(String category, int count);
    List<AptitudeQuestion> getTestQuestions(String category, int count, String difficulty);
    List<AptitudeTest> getAllTests();
    Optional<AptitudeTest> getTestById(Long id);
    AptitudeResultDto evaluateAndSaveSubmission(AptitudeSubmissionDto submissionDto, User user);
    List<AptitudeResult> getUserResults(Long userId);
    Optional<AptitudeResult> getResultById(Long id);

    // Dynamic 10-Question Examination System
    AptitudeResult startNewDynamicExam(User user, String category, String difficulty);
    Optional<AptitudeResult> getExamById(Long id);
    List<AptitudeQuestion> getExamQuestions(AptitudeResult exam);
    AptitudeResultDto submitExam(Long examId, Map<Long, String> answers, List<Long> markedForReview, int timeElapsed, User user);
    AptitudeResultDto getExamResultDetails(Long examId, User user);
}
