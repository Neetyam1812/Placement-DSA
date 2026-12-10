package com.placement.dsa.controller;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.*;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.service.ProblemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AIService aiService;
    private final ProblemService problemService;

    public AiController(AIService aiService, ProblemService problemService) {
        this.aiService = aiService;
        this.problemService = problemService;
    }

    @PostMapping("/code-review")
    public ResponseEntity<AiReviewResponseDto> reviewCode(@RequestBody AiReviewRequestDto request) {
        DailyProblem problem = null;
        if (request.getProblemId() != null) {
            problem = problemService.getProblemById(request.getProblemId()).orElse(null);
        }
        if (problem == null) {
            problem = DailyProblem.builder().title("Algorithm Solution").difficulty("Medium").topic("DSA").build();
        }

        AiReviewResponseDto review = aiService.reviewCode(problem, request.getCode(), request.getLanguage());
        return ResponseEntity.ok(review);
    }

    @PostMapping("/explain-error")
    public ResponseEntity<AiErrorExplanationDto> explainError(@RequestBody AiErrorExplanationRequestDto request) {
        DailyProblem problem = null;
        if (request.getProblemId() != null) {
            problem = problemService.getProblemById(request.getProblemId()).orElse(null);
        }
        if (problem == null) {
            problem = DailyProblem.builder().title("Algorithm Solution").difficulty("Medium").topic("DSA").build();
        }

        AiErrorExplanationDto explanation = aiService.explainError(
                problem,
                request.getLanguage() != null ? request.getLanguage() : "Java",
                request.getCode(),
                request.getErrorMessage()
        );
        return ResponseEntity.ok(explanation);
    }

    @PostMapping("/hint")
    public ResponseEntity<HintResponseDto> generateDynamicHint(@RequestParam Long problemId, @RequestParam Integer level) {
        DailyProblem problem = problemService.getProblemById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        HintResponseDto hint = aiService.generateProgressiveHint(problem, level);
        return ResponseEntity.ok(hint);
    }

    @GetMapping("/provider")
    public ResponseEntity<String> getProviderName() {
        return ResponseEntity.ok(aiService.getActiveProviderName());
    }
}
