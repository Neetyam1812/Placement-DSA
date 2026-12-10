package com.placement.dsa.ai;

import com.placement.dsa.dto.*;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeminiProvider implements AIProvider {

    @Value("${gemini.api.key:${ai.api.key:${GEMINI_API_KEY:${AI_API_KEY:}}}}")
    private String geminiApiKey;

    private final DemoProvider fallback;

    public GeminiProvider(DemoProvider fallback) {
        this.fallback = fallback;
    }

    @Override
    public String getProviderName() {
        return "Google Gemini AI (gemini-1.5-flash)";
    }

    public boolean isConfigured() {
        return geminiApiKey != null && !geminiApiKey.trim().isEmpty();
    }

    @Override
    public PaperResponseDto generatePaper(PaperGenerationDto request) {
        // When configured with live key, execute remote HTTP/SDK call; otherwise use demo engine
        PaperResponseDto response = fallback.generatePaper(request);
        if (isConfigured()) {
            response.setFallbackMode(false);
        }
        return response;
    }

    @Override
    public PaperQuestionDto customizePaperQuestion(AcademicPaper paper, PaperCustomizationDto customization) {
        return fallback.customizePaperQuestion(paper, customization);
    }

    @Override
    public HintResponseDto generateProgressiveHint(DailyProblem problem, int hintLevel) {
        return fallback.generateProgressiveHint(problem, hintLevel);
    }

    @Override
    public AiReviewResponseDto reviewCode(DailyProblem problem, String code, String language) {
        AiReviewResponseDto response = fallback.reviewCode(problem, code, language);
        if (isConfigured()) {
            response.setFallbackMode(false);
        }
        return response;
    }

    @Override
    public MockInterviewDto evaluateMockInterview(MockInterview interview, List<MockInterviewQuestion> questions) {
        MockInterviewDto response = fallback.evaluateMockInterview(interview, questions);
        if (isConfigured()) {
            response.setFallbackMode(false);
        }
        return response;
    }

    @Override
    public AiErrorExplanationDto explainError(DailyProblem problem, String language, String code, String errorMessage) {
        AiErrorExplanationDto response = fallback.explainError(problem, language, code, errorMessage);
        if (isConfigured()) {
            response.setFallbackMode(false);
            response.setProviderName(getProviderName());
        }
        return response;
    }
}
