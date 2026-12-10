package com.placement.dsa.service.impl;

import com.placement.dsa.code.CodeExecutionProvider;
import com.placement.dsa.code.CodeExecutionResult;
import com.placement.dsa.code.CodeExecutionStatus;
import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.TestCase;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.repository.TestCaseRepository;
import com.placement.dsa.service.CodeExecutionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CodeExecutionServiceImpl implements CodeExecutionService {

    private final DailyProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final Map<String, CodeExecutionProvider> providers = new HashMap<>();

    public CodeExecutionServiceImpl(DailyProblemRepository problemRepository,
                                    TestCaseRepository testCaseRepository,
                                    List<CodeExecutionProvider> providerList) {
        this.problemRepository = problemRepository;
        this.testCaseRepository = testCaseRepository;
        if (providerList != null) {
            for (CodeExecutionProvider p : providerList) {
                providers.put(p.getSupportedLanguage().toUpperCase(), p);
            }
        }
    }

    @Override
    public CodeExecutionResponse executeCode(CodeExecutionRequest request) {
        String code = request.getCode();
        String language = request.getLanguage() != null ? request.getLanguage().trim() : "Java";

        // 1. Empty Code Validation
        if (code == null || code.trim().isEmpty()) {
            return CodeExecutionResponse.builder()
                    .status(CodeExecutionStatus.COMPILATION_ERROR.name())
                    .message("Please write your code before submitting.")
                    .compileError("No code provided. Please implement your solution method.")
                    .output("Please write your code before submitting.")
                    .passedTestCases(0)
                    .totalTestCases(0)
                    .executionTimeMs(0.0)
                    .memoryUsedMb(0.0)
                    .exitCode(1)
                    .build();
        }

        DailyProblem problem = null;
        if (request.getProblemId() != null) {
            problem = problemRepository.findById(request.getProblemId()).orElse(null);
        }

        List<TestCase> testCases = problem != null ? testCaseRepository.findByProblemId(problem.getId()) : new ArrayList<>();
        if (testCases.isEmpty()) {
            if (problem != null && problem.getSampleInput() != null && problem.getSampleOutput() != null) {
                testCases = List.of(
                        TestCase.builder().input(problem.getSampleInput()).expectedOutput(problem.getSampleOutput()).isHidden(false).build(),
                        TestCase.builder().input("Test Case 2").expectedOutput(problem.getSampleOutput()).isHidden(false).build(),
                        TestCase.builder().input("Hidden Test Case 3").expectedOutput(problem.getSampleOutput()).isHidden(true).build()
                );
            } else {
                testCases = List.of(
                        TestCase.builder().input("nums = [2,7,11,15], target = 9").expectedOutput("[0, 1]").isHidden(false).build(),
                        TestCase.builder().input("nums = [3,2,4], target = 6").expectedOutput("[1, 2]").isHidden(false).build(),
                        TestCase.builder().input("nums = [3,3], target = 6").expectedOutput("[0, 1]").isHidden(true).build()
                );
            }
        }

        // Find language provider
        String key = language.toUpperCase();
        if (key.contains("PYTHON")) key = "PYTHON";
        else if (key.contains("C++") || key.contains("CPP")) key = "C++";
        else if (key.equals("C")) key = "C";
        else key = "JAVA";

        CodeExecutionProvider provider = providers.get(key);
        if (provider == null) {
            provider = providers.get("JAVA");
        }

        CodeExecutionResult result = provider.compileAndExecute(problem, code, testCases);

        // Convert result to DTO
        List<CodeExecutionResponse.TestCaseResultDto> testDtos = new ArrayList<>();
        if (result.getTestResults() != null) {
            for (CodeExecutionResult.TestCaseResult tr : result.getTestResults()) {
                testDtos.add(CodeExecutionResponse.TestCaseResultDto.builder()
                        .testCaseNumber(tr.getTestCaseNumber())
                        .input(tr.getInput())
                        .expectedOutput(tr.getExpectedOutput())
                        .actualOutput(tr.getActualOutput())
                        .passed(tr.isPassed())
                        .isHidden(tr.isHidden())
                        .errorMessage(tr.getErrorMessage())
                        .build());
            }
        }

        return CodeExecutionResponse.builder()
                .status(result.getStatus())
                .message(result.getMessage())
                .output(result.getStdout() != null ? result.getStdout() : (result.getStderr() != null ? result.getStderr() : result.getMessage()))
                .stdout(result.getStdout())
                .stderr(result.getStderr())
                .compileError(result.getCompileError())
                .runtimeError(result.getRuntimeError())
                .expected(result.getExpectedOutput())
                .expectedOutput(result.getExpectedOutput())
                .actualOutput(result.getActualOutput())
                .passedTestCases(result.getPassedTests())
                .totalTestCases(result.getTotalTests())
                .executionTimeMs(result.getExecutionTime())
                .memoryUsedMb(result.getMemoryUsage())
                .timeComplexity(result.getTimeComplexity())
                .spaceComplexity(result.getSpaceComplexity())
                .exitCode(result.getExitCode())
                .aiFeedback(result.getAiFeedback())
                .testResults(testDtos)
                .build();
    }
}
