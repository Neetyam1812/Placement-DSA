package com.placement.dsa;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.repository.MockInterviewRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class MockInterviewFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockInterviewRepository interviewRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Complete End-to-End Mock Interview Lifecycle: Configure -> Save -> Load -> Voice Chat -> Evaluation")
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testCompleteMockInterviewFlow() throws Exception {
        // Step 1: Configure & Start Mock Interview
        String requestJson = """
            {
                "companyName": "Google",
                "interviewType": "Technical",
                "difficulty": "Medium",
                "duration": 20,
                "interviewMode": "voice"
            }
        """;

        MvcResult startResult = mockMvc.perform(post("/api/interview/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.interviewId").isNumber())
                .andExpect(jsonPath("$.companyName").value("Google"))
                .andReturn();

        Map<?, ?> respMap = objectMapper.readValue(startResult.getResponse().getContentAsString(), Map.class);
        Number idNum = (Number) respMap.get("interviewId");
        Long interviewId = idNum.longValue();

        assertThat(interviewId).isNotNull().isGreaterThan(0L);

        // Step 2: Verify persistence in database
        MockInterview savedEntity = interviewRepository.findById(interviewId).orElse(null);
        assertThat(savedEntity).isNotNull();
        assertThat(savedEntity.getCompanyName()).isEqualTo("Google");
        assertThat(savedEntity.getDifficulty()).isEqualTo("Medium");

        // Step 3: Access Interview Room (Verifies fix for 'Interview not found: 1')
        mockMvc.perform(get("/mock-interview/" + interviewId))
                .andExpect(status().isOk())
                .andExpect(view().name("mock-interview-room"))
                .andExpect(model().attributeExists("interview"));

        // Step 4: Verify Browser Refresh Idempotency
        mockMvc.perform(get("/mock-interview/" + interviewId))
                .andExpect(status().isOk())
                .andExpect(view().name("mock-interview-room"));

        // Step 5: Start Interview Chat via AI Voice Endpoint (__START__)
        mockMvc.perform(post("/api/interview/" + interviewId + "/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"__START__\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.questionNumber").value(1));

        // Step 6: Submit Student Answer and receive contextual follow-up
        String studentAnswer = "In Java, a HashMap uses an array of Node buckets. Each bucket contains a singly linked list for collision chaining. When the chain exceeds TREEIFY_THRESHOLD (8), it converts to a Red-Black tree for O(log n) lookups.";
        mockMvc.perform(post("/api/interview/" + interviewId + "/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("message", studentAnswer))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").isNotEmpty());

        // Step 7: Finalize and Evaluate
        mockMvc.perform(post("/api/interview/" + interviewId + "/end"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.overallScore").isNumber())
                .andExpect(jsonPath("$.technicalScore").isNumber())
                .andExpect(jsonPath("$.problemSolvingScore").isNumber())
                .andExpect(jsonPath("$.dsaScore").isNumber())
                .andExpect(jsonPath("$.communicationScore").isNumber())
                .andExpect(jsonPath("$.conceptualClarityScore").isNumber())
                .andExpect(jsonPath("$.result").isNotEmpty());

        // Step 8: Verify Full Transcript Endpoint
        mockMvc.perform(get("/api/interview/" + interviewId + "/transcript"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.transcript").isArray());
    }

    @Test
    @DisplayName("Verify that accessing a non-existent interview throws 400/404 with meaningful error")
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void testNonExistentInterviewHandling() throws Exception {
        mockMvc.perform(get("/api/interview/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}

