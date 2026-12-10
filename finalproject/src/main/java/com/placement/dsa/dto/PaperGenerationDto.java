package com.placement.dsa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaperGenerationDto {

    // Step 0: Language
    @Builder.Default
    private String language = "English"; // English, Hindi, Gujarati, Other

    // Step 1: Basic Details
    @NotBlank(message = "Academic Level is required")
    @Builder.Default
    private String academicLevel = "Undergraduate"; // Diploma, Undergraduate, Postgraduate, Other

    @NotBlank(message = "Subject is required")
    @Builder.Default
    private String subject = "Data Structures";

    @NotBlank(message = "Topic is required")
    @Builder.Default
    private String topic = "Binary Search Trees";

    @Builder.Default
    private String institutionName = "DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING";

    // Step 2: Paper Settings
    @NotBlank(message = "Difficulty is required")
    @Builder.Default
    private String difficulty = "Medium"; // Easy, Medium, Hard

    @NotBlank(message = "Paper Type is required")
    @Builder.Default
    private String paperType = "Practice Paper"; // Practice Paper, Class Test, Mid-Term, Mock Exam, Assignment, Quiz, Interview Preparation, Question Bank

    @Min(value = 5, message = "Minimum 5 questions")
    @Max(value = 50, message = "Maximum 50 questions")
    @Builder.Default
    private Integer questionCount = 20;

    // Step 3: Question & Format
    @Builder.Default
    private List<String> questionTypes = new ArrayList<>(); // MCQ, Short Answer, Long Answer, Coding Question, etc.

    @Builder.Default
    private Integer totalMarks = 50;

    @Builder.Default
    private Integer durationMinutes = 60;

    @Builder.Default
    private String citationStyle = "IEEE"; // APA, MLA, IEEE, Chicago, Harvard, None

    // Difficulty distribution percentages
    @Builder.Default
    private Integer easyPercentage = 40;
    @Builder.Default
    private Integer mediumPercentage = 40;
    @Builder.Default
    private Integer hardPercentage = 20;

    // Formatting options
    @Builder.Default
    private String pageSize = "A4";
    @Builder.Default
    private String fontFamily = "Inter";
    @Builder.Default
    private Integer fontSize = 11;
    @Builder.Default
    private String lineSpacing = "1.5";

    // Optional Additional Attributes
    private String chapterOrSyllabus;
    private Integer requestedWordCount;
    private String additionalInstructions;
}
