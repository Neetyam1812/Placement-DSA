package com.placement.dsa.controller;

import com.placement.dsa.dto.HintResponseDto;
import com.placement.dsa.entity.Hint;
import com.placement.dsa.service.HintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hints")
public class HintController {

    private final HintService hintService;

    public HintController(HintService hintService) {
        this.hintService = hintService;
    }

    @GetMapping("/problem/{problemId}")
    public ResponseEntity<List<Hint>> getHintsForProblem(@PathVariable Long problemId) {
        return ResponseEntity.ok(hintService.getHintsForProblem(problemId));
    }

    @PostMapping("/{problemId}/{hintNumber}")
    public ResponseEntity<HintResponseDto> unlockHint(@PathVariable Long problemId, @PathVariable Integer hintNumber) {
        HintResponseDto response = hintService.unlockHint(problemId, hintNumber);
        return ResponseEntity.ok(response);
    }
}
