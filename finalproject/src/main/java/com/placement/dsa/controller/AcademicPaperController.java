package com.placement.dsa.controller;

import com.placement.dsa.dto.PaperCustomizationDto;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperQuestionDto;
import com.placement.dsa.dto.PaperResponseDto;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.AcademicPaperService;
import com.placement.dsa.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/papers")
public class AcademicPaperController {

    private final AcademicPaperService paperService;
    private final UserService userService;

    public AcademicPaperController(AcademicPaperService paperService, UserService userService) {
        this.paperService = paperService;
        this.userService = userService;
    }

    @PostMapping("/generate")
    public ResponseEntity<PaperResponseDto> generatePaper(@Valid @RequestBody PaperGenerationDto request) {
        User currentUser = userService.getCurrentUser();
        PaperResponseDto response = paperService.generateAndSavePaper(request, currentUser);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<AcademicPaper>> getAllPapers(@RequestParam(required = false) String search,
                                                            @RequestParam(required = false) String difficulty,
                                                            @RequestParam(required = false) String academicLevel) {
        User currentUser = userService.getCurrentUser();
        boolean isAdmin = currentUser != null && currentUser.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
        if (isAdmin) {
            return ResponseEntity.ok(paperService.searchPapers(search, difficulty, academicLevel));
        }
        return ResponseEntity.ok(paperService.getVisiblePapersForUser(currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaperResponseDto> getPaperById(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        if (currentUser != null && !paperService.canUserAccessPaper(id, currentUser)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(paperService.getPaperResponseDtoById(id));
    }

    @PostMapping("/{id}/customize-question")
    public ResponseEntity<PaperQuestionDto> customizeQuestion(@PathVariable Long id, @RequestBody PaperCustomizationDto customization) {
        customization.setPaperId(id);
        PaperQuestionDto updated = paperService.customizeQuestion(customization);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/answer-key")
    public ResponseEntity<PaperResponseDto> generateAnswerKey(@PathVariable Long id) {
        return ResponseEntity.ok(paperService.generateAnswerKey(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaper(@PathVariable Long id) {
        paperService.deletePaper(id);
        return ResponseEntity.noContent().build();
    }
}
