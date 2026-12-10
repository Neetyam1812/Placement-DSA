package com.placement.dsa.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeExecutionResponse {
    private String status; // ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, RUNTIME_ERROR, TIME_LIMIT_EXCEEDED, etc.
    private String message;
    private Integer passedTestCases;
    private Integer totalTestCases;
    private Double executionTimeMs;
    private Double memoryUsedMb;
    private String timeComplexity;
    private String spaceComplexity;
    private String output;
    private String stdout;
    private String stderr;
    private String compileError;
    private String runtimeError;
    private String expected;
    private String expectedOutput;
    private String actualOutput;
    private Integer exitCode;
    private String aiFeedback;
    private Boolean submissionSaved;
    private Long nextProblemId;
    private String nextProblemTitle;

    @Builder.Default
    private List<TestCaseResultDto> testResults = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TestCaseResultDto {
        private Integer testCaseNumber;
        private String input;
        private String expectedOutput;
        private String actualOutput;
        private boolean passed;
        private boolean isHidden;
        private String errorMessage;
    }
}
