package com.placement.dsa;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.SourceType;
import com.placement.dsa.repository.DailyProblemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class QuestionSourceAuditTest {

    @Autowired
    private DailyProblemRepository problemRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("All questions in the database have populated, transparent provenance metadata (Rule 3 & Rule 6)")
    void testQuestionProvenanceIntegrity() {
        List<DailyProblem> allProblems = problemRepository.findAll();
        assertFalse(allProblems.isEmpty(), "Problems repository must not be empty");

        for (DailyProblem p : allProblems) {
            assertNotNull(p.getSourceType(), "Problem '" + p.getTitle() + "' must have a non-null SourceType");
            assertNotNull(p.getSourceName(), "Problem '" + p.getTitle() + "' must have a non-null SourceName");
            assertNotNull(p.getVerificationStatus(), "Problem '" + p.getTitle() + "' must have a non-null VerificationStatus");

            // Verify that community reported questions are not falsely labeled as proprietary official questions
            if (p.getSourceType() == SourceType.COMMUNITY_REPORTED) {
                assertEquals("COMMUNITY_REPORTED_PATTERN", p.getVerificationStatus(),
                        "Unverified MNC questions must be labeled as community patterns");
            }
        }
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Problems catalogue endpoint filters by Easy difficulty and returns HTTP 200")
    void testProblemsCatalogueEndpointFilterEasy() throws Exception {
        mockMvc.perform(get("/problems").param("difficulty", "Easy"))
                .andExpect(status().isOk())
                .andExpect(view().name("problems"))
                .andExpect(model().attributeExists("problems"))
                .andExpect(content().string(containsString("Two Sum")));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Problems catalogue endpoint filters by Hard difficulty and returns HTTP 200 with Hard problems")
    void testProblemsCatalogueEndpointFilterHard() throws Exception {
        mockMvc.perform(get("/problems").param("difficulty", "Hard"))
                .andExpect(status().isOk())
                .andExpect(view().name("problems"))
                .andExpect(model().attributeExists("problems"))
                .andExpect(content().string(containsString("Trapping Rain Water")));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Problem solve page loads problem details, test cases, and provenance badge")
    void testProblemSolvePageLoadsWithProvenance() throws Exception {
        DailyProblem problem = problemRepository.findAll().get(0);
        mockMvc.perform(get("/solve/" + problem.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("solve"))
                .andExpect(model().attributeExists("problem"))
                .andExpect(content().string(containsString(problem.getTitle())))
                .andExpect(content().string(containsString("Question Source")));
    }

    @Test
    @DisplayName("Unauthenticated users cannot access student-protected solve endpoint directly")
    void testProtectedRoutesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/solve/1"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Students cannot access admin routes (proper 403 Forbidden)")
    void testStudentCannotAccessAdmin() throws Exception {
        mockMvc.perform(get("/admin/problems"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("Admin can access admin problems management console")
    void testAdminCanAccessAdminProblems() throws Exception {
        mockMvc.perform(get("/admin/problems"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/problems"));
    }
}
