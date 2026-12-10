package com.placement.dsa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebControllerEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private com.placement.dsa.repository.DailyProblemRepository problemRepository;

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testProblemsPage() throws Exception {
        mockMvc.perform(get("/problems"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testProblemWithEmptyCompanies() throws Exception {
        com.placement.dsa.entity.DailyProblem p = com.placement.dsa.entity.DailyProblem.builder()
                .title("Empty Company Problem")
                .description("Sample")
                .difficulty("Easy")
                .topic("Arrays")
                .companies(new java.util.HashSet<>())
                .build();
        problemRepository.save(p);
        mockMvc.perform(get("/daily-challenge"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testDailyChallengePage() throws Exception {
        mockMvc.perform(get("/daily-challenge"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testCompaniesPage() throws Exception {
        mockMvc.perform(get("/companies"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testAptitudePage() throws Exception {
        mockMvc.perform(get("/aptitude"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testMockInterviewPage() throws Exception {
        mockMvc.perform(get("/mock-interview"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testPaperGeneratorPage() throws Exception {
        mockMvc.perform(get("/paper-generator"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testDashboardPage() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testAdminDashboard() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk());
    }

    @Autowired
    private com.placement.dsa.service.AcademicPaperService academicPaperService;

    @Autowired
    private com.placement.dsa.repository.UserRepository userRepository;

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testPaperPreviewPageWithMcqs() throws Exception {
        com.placement.dsa.entity.User student = userRepository.findByUsername("student").orElseGet(() ->
                userRepository.findAll().stream().findFirst().orElse(null));

        com.placement.dsa.dto.PaperGenerationDto request = com.placement.dsa.dto.PaperGenerationDto.builder()
                .language("English")
                .academicLevel("Undergraduate")
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Academic Examination Paper")
                .questionCount(5)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        com.placement.dsa.dto.PaperResponseDto paper = academicPaperService.generateAndSavePaper(request, student);

        mockMvc.perform(get("/paper-preview/" + paper.getId()))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("exam-paper")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("exam-options")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("exam-option")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("exam-option-text")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("*** END OF QUESTION PAPER ***")));
    }
}
