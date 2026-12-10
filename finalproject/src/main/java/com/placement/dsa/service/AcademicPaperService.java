package com.placement.dsa.service;

import com.placement.dsa.dto.PaperCustomizationDto;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperQuestionDto;
import com.placement.dsa.dto.PaperResponseDto;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.User;

import java.util.List;
import java.util.Optional;

public interface AcademicPaperService {
    PaperResponseDto generateAndSavePaper(PaperGenerationDto request, User user);
    PaperResponseDto createAdminPaper(PaperGenerationDto request, User admin, boolean published, String assignedToEmail);
    Optional<AcademicPaper> getPaperById(Long id);
    PaperResponseDto getPaperResponseDtoById(Long id);
    List<AcademicPaper> getUserPapers(Long userId);
    List<AcademicPaper> getVisiblePapersForUser(User user);
    List<AcademicPaper> getAllPapers();
    List<AcademicPaper> searchPapers(String search, String difficulty, String academicLevel);
    AcademicPaper togglePublishStatus(Long paperId);
    boolean canUserAccessPaper(Long paperId, User user);
    PaperQuestionDto customizeQuestion(PaperCustomizationDto customization);
    PaperResponseDto generateAnswerKey(Long paperId);
    void deletePaper(Long paperId);
}
