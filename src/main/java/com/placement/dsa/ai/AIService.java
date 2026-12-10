package com.placement.dsa.ai;

import com.placement.dsa.dto.*;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;

import java.util.List;

public interface AIService {
    PaperResponseDto generatePaper(PaperGenerationDto request);
    PaperQuestionDto customizePaperQuestion(AcademicPaper paper, PaperCustomizationDto customization);
    HintResponseDto generateProgressiveHint(DailyProblem problem, int hintLevel);
    AiReviewResponseDto reviewCode(DailyProblem problem, String code, String language);
    MockInterviewDto evaluateMockInterview(MockInterview interview, List<MockInterviewQuestion> questions);
    AiErrorExplanationDto explainError(DailyProblem problem, String language, String code, String errorMessage);
    String getActiveProviderName();
}
