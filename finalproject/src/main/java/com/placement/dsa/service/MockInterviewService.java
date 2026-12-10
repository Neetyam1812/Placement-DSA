package com.placement.dsa.service;

import com.placement.dsa.dto.MockInterviewDto;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.User;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface MockInterviewService {
    MockInterview createMockInterview(String companyName, String interviewType, String difficulty, User user);
    MockInterview createMockInterview(String companyName, String interviewType, String difficulty, Integer durationMinutes, String interviewMode, User user);
    MockInterviewDto submitInterviewAnswer(Long interviewId, Integer questionNumber, String answer);
    MockInterviewDto finalizeInterview(Long interviewId);
    Map<String, Object> handleChatMessage(Long interviewId, String message);
    List<MockInterview> getUserInterviews(Long userId);
    Optional<MockInterview> getInterviewById(Long id);
}
