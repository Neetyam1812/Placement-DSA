package com.placement.dsa;

import com.placement.dsa.ai.DemoProvider;
import com.placement.dsa.code.*;
import com.placement.dsa.dto.AiErrorExplanationDto;
import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.dto.HintResponseDto;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperResponseDto;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.TestCase;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.repository.TestCaseRepository;
import com.placement.dsa.service.impl.CodeExecutionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProblemExecutionTest {

    @Mock
    private DailyProblemRepository problemRepository;

    @Mock
    private TestCaseRepository testCaseRepository;

    private CodeExecutionServiceImpl codeExecutionService;
    private DemoProvider demoProvider;

    @BeforeEach
    void setUp() {
        List<CodeExecutionProvider> providers = List.of(
                new JavaExecutionProvider(),
                new PythonExecutionProvider(),
                new CppExecutionProvider(),
                new CExecutionProvider()
        );
        codeExecutionService = new CodeExecutionServiceImpl(problemRepository, testCaseRepository, providers);
        demoProvider = new DemoProvider();
    }

    @Test
    void testEmptyCodeValidation() {
        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(1L).code("   ").language("Java").build()
        );

        assertEquals("COMPILATION_ERROR", response.getStatus());
        assertTrue(response.getMessage().contains("Please write your code before submitting"));
        assertEquals(0, response.getPassedTestCases());
    }

    @Test
    void testJavaCompilationError() {
        DailyProblem problem = DailyProblem.builder().id(1L).title("Two Sum").build();
        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));

        // Missing semicolon on line
        String invalidJava = """
            public class Solution {
                public int[] twoSum(int[] nums, int target) {
                    int x = 10
                    return new int[]{0, 1};
                }
            }
            """;

        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(1L).code(invalidJava).language("Java").build()
        );

        assertEquals("COMPILATION_ERROR", response.getStatus());
        assertTrue(response.getCompileError().contains("error: ';' expected"));
    }

    @Test
    void testJavaExecution() {
        DailyProblem problem = DailyProblem.builder()
                .id(1L)
                .title("Two Sum")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(n)")
                .build();

        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(testCaseRepository.findByProblemId(1L)).thenReturn(List.of(
                TestCase.builder().input("nums = [2,7,11,15], target = 9").expectedOutput("[0, 1]").isHidden(false).build()
        ));

        String javaCode = """
            public class Solution {
                public int[] twoSum(int[] nums, int target) {
                    Map<Integer, Integer> map = new HashMap<>();
                    for (int i = 0; i < nums.length; i++) {
                        int comp = target - nums[i];
                        if (map.containsKey(comp)) return new int[]{map.get(comp), i};
                        map.put(nums[i], i);
                    }
                    return new int[]{};
                }
            }
            """;

        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(1L).code(javaCode).language("Java").build()
        );

        assertEquals("ACCEPTED", response.getStatus());
        assertEquals(1, response.getPassedTestCases());
        assertEquals("O(n)", response.getTimeComplexity());
    }

    @Test
    void testPythonExecution() {
        DailyProblem problem = DailyProblem.builder()
                .id(2L)
                .title("Best Time to Buy and Sell Stock")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .build();

        when(problemRepository.findById(2L)).thenReturn(Optional.of(problem));
        when(testCaseRepository.findByProblemId(2L)).thenReturn(List.of(
                TestCase.builder().input("prices = [7,1,5,3,6,4]").expectedOutput("5").isHidden(false).build()
        ));

        String pythonCode = """
            class Solution:
                def maxProfit(self, prices: List[int]) -> int:
                    min_price, max_profit = float('inf'), 0
                    for p in prices:
                        min_price = min(min_price, p)
                        max_profit = max(max_profit, p - min_price)
                    return max_profit
            """;

        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(2L).code(pythonCode).language("Python").build()
        );

        assertEquals("ACCEPTED", response.getStatus());
        assertEquals(1, response.getPassedTestCases());
    }

    @Test
    void testCppExecution() {
        DailyProblem problem = DailyProblem.builder()
                .id(14L)
                .title("Binary Search")
                .expectedTimeComplexity("O(log n)")
                .expectedSpaceComplexity("O(1)")
                .build();

        when(problemRepository.findById(14L)).thenReturn(Optional.of(problem));
        when(testCaseRepository.findByProblemId(14L)).thenReturn(List.of(
                TestCase.builder().input("nums = [-1,0,3,5,9,12], target = 9").expectedOutput("4").isHidden(false).build()
        ));

        String cppCode = """
            class Solution {
            public:
                int search(vector<int>& nums, int target) {
                    int l = 0, r = nums.size() - 1;
                    while (l <= r) {
                        int mid = l + (r - l) / 2;
                        if (nums[mid] == target) return mid;
                        if (nums[mid] < target) l = mid + 1;
                        else r = mid - 1;
                    }
                    return -1;
                }
            };
            """;

        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(14L).code(cppCode).language("C++").build()
        );

        assertEquals("ACCEPTED", response.getStatus());
        assertEquals(1, response.getPassedTestCases());
    }

    @Test
    void testCExecution() {
        DailyProblem problem = DailyProblem.builder()
                .id(1L)
                .title("Two Sum")
                .expectedTimeComplexity("O(n)")
                .expectedSpaceComplexity("O(1)")
                .build();

        when(problemRepository.findById(1L)).thenReturn(Optional.of(problem));
        when(testCaseRepository.findByProblemId(1L)).thenReturn(List.of(
                TestCase.builder().input("nums = [2,7,11,15], target = 9").expectedOutput("[0, 1]").isHidden(false).build()
        ));

        String cCode = """
            int* twoSum(int* nums, int numsSize, int target, int* returnSize) {
                *returnSize = 2;
                int* res = (int*)malloc(2 * sizeof(int));
                res[0] = 0;
                res[1] = 1;
                return res;
            }
            """;

        CodeExecutionResponse response = codeExecutionService.executeCode(
                CodeExecutionRequest.builder().problemId(1L).code(cCode).language("C").build()
        );

        assertEquals("ACCEPTED", response.getStatus());
        assertEquals(1, response.getPassedTestCases());
    }

    @Test
    void testProgressiveHints() {
        DailyProblem dpProblem = DailyProblem.builder()
                .id(13L)
                .title("Coin Change")
                .topic("Dynamic Programming")
                .expectedTimeComplexity("O(amount * n)")
                .expectedSpaceComplexity("O(amount)")
                .build();

        HintResponseDto hint1 = demoProvider.generateProgressiveHint(dpProblem, 1);
        assertTrue(hint1.getContent().contains("Hint 1"));

        HintResponseDto hint5 = demoProvider.generateProgressiveHint(dpProblem, 5);
        assertTrue(hint5.getContent().contains("Pseudocode") || hint5.getContent().contains("map"));
    }

    @Test
    void testAiErrorExplanation() {
        DailyProblem problem = DailyProblem.builder().id(1L).title("Two Sum").topic("Arrays").build();
        AiErrorExplanationDto explanation = demoProvider.explainError(
                problem,
                "Java",
                "int x = 10",
                "Solution.java:3: error: ';' expected"
        );

        assertNotNull(explanation);
        assertTrue(explanation.getWhatHappened().contains("semicolon"));
        assertTrue(explanation.getHowToFix().contains(";"));
        assertEquals("Syntax Basics", explanation.getConceptToRevise());
    }

    @Test
    void testTopicWisePaperGeneration() {
        // Test 1: Operating Systems - Process Scheduling
        PaperGenerationDto osReq = PaperGenerationDto.builder()
                .subject("Operating Systems")
                .topic("Process Scheduling")
                .questionCount(10)
                .totalMarks(50)
                .language("English")
                .build();

        var osPaper = demoProvider.generatePaper(osReq);
        assertNotNull(osPaper);
        assertEquals(10, osPaper.getQuestions().size());
        assertTrue(osPaper.getTitle().contains("Process Scheduling"));
        assertTrue(osPaper.getQuestions().get(0).getQuestionText().contains("Process Scheduling") || osPaper.getQuestions().get(0).getQuestionText().contains("Shortest Job First"));

        // Test 2: DBMS - Normalization & BCNF
        PaperGenerationDto dbmsReq = PaperGenerationDto.builder()
                .subject("Database Management Systems")
                .topic("Normalization")
                .questionCount(5)
                .totalMarks(30)
                .language("English")
                .build();

        var dbmsPaper = demoProvider.generatePaper(dbmsReq);
        assertNotNull(dbmsPaper);
        assertEquals(5, dbmsPaper.getQuestions().size());
        assertTrue(dbmsPaper.getQuestions().get(0).getQuestionText().contains("Normalization") || dbmsPaper.getQuestions().get(0).getQuestionText().contains("normal form"));
    }
}

