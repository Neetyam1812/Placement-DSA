package com.placement.dsa.code;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.TestCase;

import java.util.List;

public interface CodeExecutionProvider {
    String getSupportedLanguage();
    CodeExecutionResult compileAndExecute(DailyProblem problem, String code, List<TestCase> testCases);
}
