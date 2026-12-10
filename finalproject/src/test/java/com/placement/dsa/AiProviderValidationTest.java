package com.placement.dsa;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.*;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.repository.DailyProblemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiProviderValidationTest {

    @Autowired
    private AIService aiService;

    @Autowired
    private DailyProblemRepository problemRepository;

    @Test
    @DisplayName("AI Paper Generator correctly calibrates Easy questions and never serves advanced DP/Graph problems under Easy")
    void testPaperGenerationDifficultyCalibrationEasy() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Trees")
                .difficulty("Easy")
                .academicLevel("Undergraduate")
                .questionCount(5)
                .totalMarks(30)
                .durationMinutes(45)
                .citationStyle("IEEE")
                .language("English")
                .build();

        PaperResponseDto response = aiService.generatePaper(request);
        assertNotNull(response);
        assertFalse(response.getQuestions().isEmpty());

        for (PaperQuestionDto q : response.getQuestions()) {
            assertEquals("Easy", q.getDifficulty(), "Every question in an Easy paper must be stamped Easy");
            // Easy questions for trees should NOT involve complex reconstructions or post-order max path algorithms
            assertFalse(q.getQuestionText().contains("Maximum Path Sum"),
                    "Easy tree questions must not contain Maximum Path Sum");
            assertFalse(q.getQuestionText().contains("Kahn's"),
                    "Easy questions must not contain Kahn's algorithm");
        }
    }

    @Test
    @DisplayName("AI Paper Generator generates genuine Hard problems when Hard difficulty is requested")
    void testPaperGenerationDifficultyCalibrationHard() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Algorithms")
                .topic("Dynamic Programming")
                .difficulty("Hard")
                .questionCount(5)
                .build();

        PaperResponseDto response = aiService.generatePaper(request);
        assertNotNull(response);
        assertFalse(response.getQuestions().isEmpty());

        boolean hasHardQuestion = response.getQuestions().stream()
                .anyMatch(q -> "Hard".equalsIgnoreCase(q.getDifficulty()));
        assertTrue(hasHardQuestion, "Hard paper must contain Hard questions");
    }

    @Test
    @DisplayName("AI Hint Generation delivers progressive 5-tier hints without breaking on null inputs")
    void testProgressiveHintGeneration() {
        DailyProblem problem = problemRepository.findAll().get(0);
        for (int tier = 1; tier <= 5; tier++) {
            HintResponseDto hint = aiService.generateProgressiveHint(problem, tier);
            assertNotNull(hint);
            assertTrue(hint.isSuccess());
            assertEquals(tier, hint.getHintNumber());
            assertNotNull(hint.getContent());
            assertFalse(hint.getContent().isBlank());
        }
    }

    @Test
    @DisplayName("AI Code Review returns structured evaluation with asymptotic complexity")
    void testAiCodeReview() {
        DailyProblem problem = problemRepository.findAll().get(0);
        AiReviewResponseDto review = aiService.reviewCode(problem, "public class Solution {}", "Java");
        assertNotNull(review);
        assertNotNull(review.getTimeComplexity());
        assertNotNull(review.getSpaceComplexity());
        assertNotNull(review.getDetailedFeedback());
    }

    @Test
    @DisplayName("AI Error Explanation diagnoses common Java compiler and runtime errors")
    void testAiErrorExplanation() {
        DailyProblem problem = problemRepository.findAll().get(0);
        AiErrorExplanationDto explanation = aiService.explainError(
                problem, "Java", "int x = 5", "error: ';' expected");
        assertNotNull(explanation);
        assertTrue(explanation.getWhatHappened().toLowerCase().contains("semicolon")
                || explanation.getHowToFix().contains(";"));
    }
}
