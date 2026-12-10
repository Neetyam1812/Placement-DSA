package com.placement.dsa.service;

import com.placement.dsa.dto.HintResponseDto;
import com.placement.dsa.entity.Hint;

import java.util.List;

public interface HintService {
    List<Hint> getHintsForProblem(Long problemId);
    HintResponseDto unlockHint(Long problemId, Integer hintNumber);
}
