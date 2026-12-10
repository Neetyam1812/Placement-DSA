package com.placement.dsa.service.impl;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.HintResponseDto;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.Hint;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.repository.HintRepository;
import com.placement.dsa.service.HintService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HintServiceImpl implements HintService {

    private final HintRepository hintRepository;
    private final DailyProblemRepository problemRepository;
    private final AIService aiService;

    public HintServiceImpl(HintRepository hintRepository,
                           DailyProblemRepository problemRepository,
                           AIService aiService) {
        this.hintRepository = hintRepository;
        this.problemRepository = problemRepository;
        this.aiService = aiService;
    }

    @Override
    public List<Hint> getHintsForProblem(Long problemId) {
        return hintRepository.findByProblemIdOrderByHintNumberAsc(problemId);
    }

    @Override
    public HintResponseDto unlockHint(Long problemId, Integer hintNumber) {
        DailyProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        Optional<Hint> dbHint = hintRepository.findByProblemIdAndHintNumber(problemId, hintNumber);
        if (dbHint.isPresent()) {
            Hint h = dbHint.get();
            return HintResponseDto.builder()
                    .id(h.getId())
                    .problemId(problemId)
                    .hintNumber(h.getHintNumber())
                    .hintType(h.getHintType())
                    .content(h.getContent())
                    .unlockedCount(hintNumber)
                    .totalHints(5)
                    .success(true)
                    .message("Hint " + hintNumber + " unlocked.")
                    .build();
        }

        // Generate dynamically using AI Service
        return aiService.generateProgressiveHint(problem, hintNumber);
    }
}
