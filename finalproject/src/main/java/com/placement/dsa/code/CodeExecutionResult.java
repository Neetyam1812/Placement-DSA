package com.placement.dsa.code;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeExecutionResult {
    private String status; // ACCEPTED, WRONG_ANSWER, COMPILATION_ERROR, RUNTIME_ERROR, TIME_LIMIT_EXCEEDED, etc.
    private String message;
    private String stdout;
    private String stderr;
    private String compileError;
    private String runtimeError;
    private String expectedOutput;
    private String actualOutput;
    private Integer passedTests;
    private Integer totalTests;
    private Double executionTime; // in ms
    private Double memoryUsage;   // in MB
    private Integer exitCode;
    private String timeComplexity;
    private String spaceComplexity;
    private String aiFeedback;

    @Builder.Default
    private List<TestCaseResult> testResults = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TestCaseResult {
        private Integer testCaseNumber;
        private String input;
        private String expectedOutput;
        private String actualOutput;
        private boolean passed;
        private boolean isHidden;
        private String errorMessage;
    }
}
