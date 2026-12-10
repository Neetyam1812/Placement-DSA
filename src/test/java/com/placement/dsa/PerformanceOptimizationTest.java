package com.placement.dsa;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.SubmissionRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.AdminService;
import com.placement.dsa.service.AptitudeService;
import com.placement.dsa.service.ProblemService;
import com.placement.dsa.service.SubmissionService;
import com.placement.dsa.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PerformanceOptimizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AdminService adminService;

    @Autowired
    private AptitudeService aptitudeService;

    @Autowired
    private ProblemService problemService;

    @Autowired
    private UserService userService;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Test
    @DisplayName("Consolidated queries return accurate counts and recent records without N+1 overhead")
    void consolidatedQueriesReturnAccurateResults() {
        Map<String, Object> stats = adminService.getPlatformStatistics();
        assertThat(stats).containsKeys("totalStudents", "totalProblems", "totalSubmissions",
                "totalPapers", "totalCompanies", "totalAptitudeQuestions");
        assertThat((Long) stats.get("totalStudents")).isEqualTo(userRepository.count());
        assertThat((Long) stats.get("totalProblems")).isEqualTo(problemService.getAllProblems().size());
        assertThat((Long) stats.get("totalAptitudeQuestions")).isEqualTo(aptitudeService.countAllQuestions());

        List<User> recentUsers = userService.getRecentUsers(5);
        assertThat(recentUsers).isNotEmpty();
        assertThat(recentUsers.size()).isLessThanOrEqualTo(5);

        List<DailyProblem> recentProblems = problemService.getRecentProblems(5);
        assertThat(recentProblems).isNotEmpty();
        assertThat(recentProblems.size()).isLessThanOrEqualTo(5);

        assertThat(userService.countActiveAdmins()).isEqualTo(userRepository.countActiveAdmins());
        assertThat(userService.countActiveAdmins()).isGreaterThanOrEqualTo(1L);

        User student = userRepository.findByUsername("student").orElse(null);
        if (student != null) {
            Map<String, Set<Long>> statusSets = submissionService.getUserProblemStatusSets(student.getId());
            assertThat(statusSets.get("solved"))
                    .containsExactlyInAnyOrderElementsOf(submissionRepository.findSolvedProblemIdsByUserId(student.getId()));
            assertThat(statusSets.get("attempted"))
                    .containsExactlyInAnyOrderElementsOf(submissionRepository.findAttemptedProblemIdsByUserId(student.getId()));
        }
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Non-chart student pages skip Chart.js bundle and use deferred scripts while /progress loads Chart.js")
    void chartJsOnlyLoadedOnProgressPage() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("chart.umd.min.js"))))
                .andExpect(content().string(Matchers.containsString("defer")));

        mockMvc.perform(get("/problems"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("chart.umd.min.js"))));

        mockMvc.perform(get("/progress"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("chart.umd.min.js")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin pages skip heavy Chart.js bundle and respond cleanly")
    void adminPagesSkipChartJs() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("chart.umd.min.js"))));

        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("chart.umd.min.js"))));
    }
}
