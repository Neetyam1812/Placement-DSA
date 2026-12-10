package com.placement.dsa;

import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperResponseDto;
import com.placement.dsa.dto.ProgressSummaryDto;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.*;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class PlatformFunctionalFixesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DailyProblemRepository problemRepository;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private ProblemService problemService;

    @Autowired
    private AcademicPaperService academicPaperService;

    @Autowired
    private AcademicPaperRepository paperRepository;

    @Autowired
    private AptitudeResultRepository aptitudeResultRepository;

    @Autowired
    private AptitudeQuestionRepository aptitudeQuestionRepository;

    @Autowired
    private AptitudeService aptitudeService;

    @Autowired
    private AnalyticsService analyticsService;

    private User createStudent(String username, String email) {
        Role studentRole = roleRepository.findByName("ROLE_STUDENT")
                .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_STUDENT")));
        return userRepository.save(User.builder()
                .username(username)
                .email(email)
                .fullName("Test " + username)
                .password("$2a$10$dummyHashedPasswordValueForTests123456")
                .roles(Set.of(studentRole))
                .enabled(true)
                .emailVerified(true)
                .build());
    }

    private User getOrCreateAdmin() {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
        return userRepository.findByUsername("admin").orElseGet(() ->
                userRepository.save(User.builder()
                        .username("admin")
                        .email("admin@placementdsa.com")
                        .fullName("Admin User")
                        .password("$2a$10$dummyAdminHash")
                        .roles(Set.of(adminRole))
                        .enabled(true)
                        .emailVerified(true)
                        .build()));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("1. Coding Playground does not leak solutions on initial open or REST API and unlocks only on explicit reveal")
    void testCodingSolutionNotLeakedAndExplicitRevealWorks() throws Exception {
        DailyProblem problem = problemRepository.findPublishedProblems().get(0);
        String javaSolution = problem.getSolutionCodeJava();
        assertThat(javaSolution).isNotBlank();

        // HTML solve page must NOT embed data-solution-* attributes or complete Java solution code
        mockMvc.perform(get("/solve/" + problem.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("data-solution-java"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString(javaSolution.trim()))))
                .andExpect(content().string(Matchers.containsString("revealSolutionBtn")))
                .andExpect(content().string(Matchers.containsString("Not Submitted")));

        // REST API GET /api/problems/{id} must omit solutionCode* and solutionApproach
        mockMvc.perform(get("/api/problems/" + problem.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solutionCodeJava").doesNotExist())
                .andExpect(jsonPath("$.solutionApproach").doesNotExist());

        // Explicit Reveal POST /api/problems/{id}/solution returns complete solution
        mockMvc.perform(post("/api/problems/" + problem.getId() + "/solution"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.revealed").value(true))
                .andExpect(jsonPath("$.solutions.Java").value(javaSolution));
    }

    @Test
    @DisplayName("2. Submission saves ACCEPTED (uppercase), increments solved count, rejects untouched starter stub, and computes next problem")
    void testSubmissionEvaluationSolvedCountAndNextProblem() {
        User user = createStudent("coder_verify", "coder_verify@test.edu");
        DailyProblem p1 = problemRepository.findPublishedProblems().get(0);

        // Submitting unmodified starter template should fail (WRONG_ANSWER)
        CodeExecutionResponse stubResp = submissionService.submitSolution(
                CodeExecutionRequest.builder()
                        .problemId(p1.getId())
                        .language("Java")
                        .code(p1.getStarterCodeJava())
                        .build(),
                user
        );
        assertThat(stubResp.getStatus()).isEqualTo("WRONG_ANSWER");
        assertThat(submissionRepository.countDistinctSolvedProblemsByUserId(user.getId())).isZero();

        // Submitting valid implementation should save ACCEPTED and return next problem
        CodeExecutionResponse accResp = submissionService.submitSolution(
                CodeExecutionRequest.builder()
                        .problemId(p1.getId())
                        .language("Java")
                        .code(p1.getSolutionCodeJava())
                        .build(),
                user
        );
        assertThat(accResp.getStatus()).isEqualTo("ACCEPTED");
        assertThat(accResp.getSubmissionSaved()).isTrue();
        assertThat(accResp.getNextProblemId()).isNotNull().isNotEqualTo(p1.getId());
        assertThat(submissionRepository.countDistinctSolvedProblemsByUserId(user.getId())).isEqualTo(1L);
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("3. Aptitude exam and result review expose high-contrast accessible option states")
    void testAptitudeUiContrastClasses() throws Exception {
        mockMvc.perform(get("/aptitude/result/1")); // non-existent safe check ignored below

        mockMvc.perform(get("/aptitude"))
                .andExpect(status().isOk());

        User stu = userRepository.findByUsername("student").orElseThrow();
        AptitudeResult inProgress = aptitudeService.startNewDynamicExam(stu, "Quantitative", "Easy");

        mockMvc.perform(get("/aptitude/exam/" + inProgress.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("opt-key-pill")))
                .andExpect(content().string(Matchers.containsString("role=\"radio\"")));

        AptitudeResult saved = aptitudeResultRepository.save(AptitudeResult.builder()
                .user(userRepository.findByUsername("student").orElseThrow())
                .category("Quantitative")
                .difficulty("Medium")
                .score(8)
                .totalQuestions(10)
                .accuracy(80.0)
                .correctCount(8)
                .wrongCount(2)
                .unansweredCount(0)
                .performanceStatus("PASS")
                .status("COMPLETED")
                .completedAt(LocalDateTime.now())
                .build());

        mockMvc.perform(get("/aptitude/result/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("color: #0F172A !important")))
                .andExpect(content().string(Matchers.containsString("opt-correct")))
                .andExpect(content().string(Matchers.containsString("opt-wrong-selected")));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("4. Admin Draft vs Published Problems & Papers enforce strict visibility for students")
    void testAdminDraftAndPublishedVisibility() throws Exception {
        DailyProblem draftProb = problemService.createOrUpdateProblem(DailyProblem.builder()
                .title("Secret Admin Draft Problem XYZ")
                .description("Draft problem only for admin.")
                .difficulty("Medium")
                .topic("Graphs")
                .published(false)
                .starterCodeJava("public class Solution {}")
                .build());

        DailyProblem pubProb = problemService.createOrUpdateProblem(DailyProblem.builder()
                .title("Published Admin Challenge ABC")
                .description("Public problem created by admin.")
                .difficulty("Easy")
                .topic("Arrays")
                .published(true)
                .starterCodeJava("public class Solution {}")
                .build());

        // Student sees published problem, does NOT see draft problem
        mockMvc.perform(get("/problems"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Published Admin Challenge ABC")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Secret Admin Draft Problem XYZ"))));

        // Direct /solve access to draft problem redirects student away
        mockMvc.perform(get("/solve/" + draftProb.getId()))
                .andExpect(status().is3xxRedirection());

        // Publishing the draft reveals it immediately
        problemService.togglePublishStatus(draftProb.getId());
        mockMvc.perform(get("/problems"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Secret Admin Draft Problem XYZ")));

        // Papers: Admin Published paper visible to student; Admin Draft paper hidden
        User admin = getOrCreateAdmin();
        PaperResponseDto publishedPaper = academicPaperService.createAdminPaper(
                PaperGenerationDto.builder()
                        .subject("Operating Systems")
                        .topic("Deadlocks Public Paper")
                        .difficulty("Medium")
                        .paperType("Mock Exam")
                        .questionCount(5)
                        .totalMarks(25)
                        .durationMinutes(30)
                        .build(),
                admin, true, null);

        PaperResponseDto draftPaper = academicPaperService.createAdminPaper(
                PaperGenerationDto.builder()
                        .subject("Compiler Design")
                        .topic("Secret Draft Parsing Paper")
                        .difficulty("Hard")
                        .paperType("Mid-Term")
                        .questionCount(5)
                        .totalMarks(25)
                        .durationMinutes(30)
                        .build(),
                admin, false, null);

        PaperResponseDto targetedOtherPaper = academicPaperService.createAdminPaper(
                PaperGenerationDto.builder()
                        .subject("Networks")
                        .topic("Targeted Private Student Paper")
                        .difficulty("Easy")
                        .paperType("Quiz")
                        .questionCount(5)
                        .totalMarks(20)
                        .durationMinutes(20)
                        .build(),
                admin, true, "other_student@testuni.edu");

        mockMvc.perform(get("/my-papers"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Deadlocks Public Paper")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Secret Draft Parsing Paper"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("Targeted Private Student Paper"))));

        mockMvc.perform(get("/paper-preview/" + publishedPaper.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/paper-preview/" + draftPaper.getId()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/paper-preview/" + targetedOtherPaper.getId()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("5. Admin can create Aptitude MCQ question stored directly in DB")
    void testAdminCreateAptitudeQuestion() throws Exception {
        long before = aptitudeQuestionRepository.count();
        mockMvc.perform(post("/admin/aptitude/questions/save")
                        .param("category", "Quantitative")
                        .param("difficulty", "Easy")
                        .param("subTopic", "Percentages")
                        .param("question", "What is 25% of 200?")
                        .param("optionA", "25")
                        .param("optionB", "50")
                        .param("optionC", "75")
                        .param("optionD", "100")
                        .param("correctOption", "B")
                        .param("explanation", "200 * 0.25 = 50"))
                .andExpect(status().is3xxRedirection());

        assertThat(aptitudeQuestionRepository.count()).isEqualTo(before + 1);
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("6. Student Portfolio removed from student nav/dashboard and replaced by real Placement Analytics")
    void testPortfolioRemovedAndRealPlacementAnalyticsComputed() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("Student Portfolio"))))
                .andExpect(content().string(Matchers.containsString("Placement Analytics")))
                .andExpect(content().string(Matchers.containsString("My Account")));

        mockMvc.perform(get("/portfolio"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/progress"));

        // Fresh user with zero activity must have 0 metrics and empty-state prompt (no hardcoded fake counts)
        User fresh = createStudent("fresh_analytics_user", "fresh@analytics.edu");
        ProgressSummaryDto emptySummary = analyticsService.getStudentProgressSummary(fresh.getId());
        assertThat(emptySummary.getProblemsSolved()).isZero();
        assertThat(emptySummary.getProblemsAttempted()).isZero();
        assertThat(emptySummary.getAccuracyPercent()).isZero();
        assertThat(emptySummary.getAverageAptitudeScore()).isZero();
        assertThat(emptySummary.getPlacementReadiness()).isZero();
        assertThat(emptySummary.isHasSufficientData()).isFalse();

        // Add 1 ACCEPTED Easy submission, 1 WRONG Medium submission, and 1 COMPLETED Aptitude test (80%)
        DailyProblem easyProb = problemRepository.findPublishedProblems().stream()
                .filter(p -> "Easy".equalsIgnoreCase(p.getDifficulty()))
                .findFirst().orElseThrow();
        DailyProblem medProb = problemRepository.findPublishedProblems().stream()
                .filter(p -> "Medium".equalsIgnoreCase(p.getDifficulty()))
                .findFirst().orElseThrow();

        submissionRepository.save(Submission.builder()
                .user(fresh).problem(easyProb).code("class Solution {}").language("Java")
                .status("ACCEPTED").passedTestCases(3).totalTestCases(3).build());
        submissionRepository.save(Submission.builder()
                .user(fresh).problem(medProb).code("class Solution {}").language("Java")
                .status("WRONG_ANSWER").passedTestCases(0).totalTestCases(3).build());
        aptitudeResultRepository.save(AptitudeResult.builder()
                .user(fresh).category("Quantitative").difficulty("Medium")
                .score(8).totalQuestions(10).accuracy(80.0).performanceStatus("PASS")
                .status("COMPLETED").completedAt(LocalDateTime.now()).build());

        ProgressSummaryDto populated = analyticsService.getStudentProgressSummary(fresh.getId());
        assertThat(populated.isHasSufficientData()).isTrue();
        assertThat(populated.getProblemsAttempted()).isEqualTo(2);
        assertThat(populated.getProblemsSolved()).isEqualTo(1);
        assertThat(populated.getAccuracyPercent()).isEqualTo(50.0);
        assertThat(populated.getDifficultyBreakdown().get("Easy")).isEqualTo(1);
        assertThat(populated.getDifficultyBreakdown().get("Medium")).isEqualTo(0);
        assertThat(populated.getAverageAptitudeScore()).isEqualTo(80.0);
        assertThat(populated.getAptitudeTestsCount()).isEqualTo(1L);
        assertThat(populated.getRecentAptitudeResults()).hasSize(1);
        assertThat(populated.getWeeklyActivity()).hasSize(7);
        assertThat(populated.getTopicMastery()).containsKey(easyProb.getTopic());
    }
}
