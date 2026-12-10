package com.placement.dsa.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperResponseDto {
    private Long id;
    private String title;
    private String institutionName;
    private String subject;
    private String topic;
    private String academicLevel;
    private String difficulty;
    private String paperType;
    private Integer questionCount;
    private Integer totalMarks;
    private Integer durationMinutes;
    private String citationStyle;
    private String instructions;
    private String referencesText;
    private boolean answerKeyGenerated;
    private LocalDateTime createdAt;
    private boolean fallbackMode;

    // Structured Academic Paper Fields
    private String abstractText;
    private String introduction;
    private String discussion;
    private String conclusion;
    private String language;
    private Integer wordCount;
    private String validationStatus;

    @Builder.Default
    private List<String> keywords = new ArrayList<>();

    @Builder.Default
    private List<PaperSectionDto> sections = new ArrayList<>();

    @Builder.Default
    private List<PaperReferenceDto> referenceItems = new ArrayList<>();

    @Builder.Default
    private List<PaperQuestionDto> questions = new ArrayList<>();

    @Builder.Default
    private List<String> citations = new ArrayList<>();
}
