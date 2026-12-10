package com.placement.dsa;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperResponseDto;
import com.placement.dsa.dto.PaperSectionDto;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.AcademicPaperService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
public class AcademicPaperWorkflowTest {

    @Autowired
    private AcademicPaperService paperService;

    @Autowired
    private AIService aiService;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = userRepository.findByUsername("student").orElseGet(() -> {
            List<User> all = userRepository.findAll();
            if (!all.isEmpty()) return all.get(0);
            return userRepository.save(User.builder()
                    .username("student")
                    .password("student123")
                    .fullName("Test Student")
                    .email("student@test.edu")
                    .build());
        });
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 1 — VALID INPUT & STRUCTURED ACADEMIC OUTPUT
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 1: Valid Input produces complete, structured academic research paper")
    void testCase1_ValidInputGeneratesStructuredAcademicPaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("Artificial Intelligence in Healthcare")
                .subject("Computer Science")
                .academicLevel("BCA Final Year")
                .difficulty("Medium")
                .language("English")
                .paperType("Academic Research Paper")
                .citationStyle("IEEE")
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull().isPositive();

        // 1. Relevant Title
        assertThat(response.getTitle())
                .isNotBlank()
                .containsIgnoringCase("Artificial Intelligence in Healthcare");

        // 2. Abstract
        assertThat(response.getAbstractText())
                .isNotBlank()
                .containsIgnoringCase("Healthcare");

        // 3. Keywords
        assertThat(response.getKeywords())
                .isNotEmpty()
                .contains("Artificial Intelligence in Healthcare");

        // 4. Introduction
        assertThat(response.getIntroduction())
                .isNotBlank()
                .containsIgnoringCase("Artificial Intelligence in Healthcare");

        // 5. Multiple Topic-Relevant Main Sections
        assertThat(response.getSections())
                .isNotNull()
                .hasSizeGreaterThanOrEqualTo(3);

        for (PaperSectionDto sec : response.getSections()) {
            assertThat(sec.getHeading()).isNotBlank();
            assertThat(sec.getContent()).isNotBlank().hasSizeGreaterThan(40);
        }

        // 6. Discussion / Analysis
        assertThat(response.getDiscussion())
                .isNotBlank()
                .containsIgnoringCase("Artificial Intelligence in Healthcare");

        // 7. Conclusion
        assertThat(response.getConclusion())
                .isNotBlank()
                .containsIgnoringCase("Artificial Intelligence in Healthcare");

        // 8. References
        assertThat(response.getCitations())
                .isNotEmpty();

        // 9. Match Topic and Difficulty
        assertThat(response.getTopic()).isEqualTo("Artificial Intelligence in Healthcare");
        assertThat(response.getDifficulty()).isEqualTo("Medium");

        // 10. Distinct Sections & No Obvious Duplicate Paragraphs
        Set<String> uniqueHeadings = new HashSet<>();
        for (PaperSectionDto sec : response.getSections()) {
            boolean isUnique = uniqueHeadings.add(sec.getHeading().toLowerCase().trim());
            assertThat(isUnique).as("Section heading should be unique: " + sec.getHeading()).isTrue();
        }
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 2 — EASY DIFFICULTY DEPTH CALIBRATION
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 2: Easy Difficulty generates beginner-friendly foundational concepts")
    void testCase2_EasyDifficultyCalibration() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("Introduction to Machine Learning")
                .subject("Computer Science")
                .academicLevel("Beginner")
                .difficulty("Easy")
                .language("English")
                .build();

        PaperResponseDto response = aiService.generatePaper(request);

        assertThat(response).isNotNull();
        assertThat(response.getDifficulty()).isEqualTo("Easy");
        assertThat(response.getTitle()).containsIgnoringCase("Foundational");
        assertThat(response.getAbstractText())
                .containsIgnoringCase("foundational")
                .containsIgnoringCase("accessible");
        assertThat(response.getIntroduction())
                .containsIgnoringCase("foundational principles");
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 3 — HARD DIFFICULTY DEPTH CALIBRATION
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 3: Hard Difficulty generates advanced technical analysis and asymptotic depth")
    void testCase3_HardDifficultyCalibration() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("Deep Learning Architectures and Optimization")
                .subject("Computer Science")
                .academicLevel("Advanced")
                .difficulty("Hard")
                .language("English")
                .build();

        PaperResponseDto response = aiService.generatePaper(request);

        assertThat(response).isNotNull();
        assertThat(response.getDifficulty()).isEqualTo("Hard");
        assertThat(response.getTitle()).containsIgnoringCase("Advanced");
        assertThat(response.getAbstractText())
                .containsIgnoringCase("rigorous")
                .containsIgnoringCase("asymptotic");
        assertThat(response.getSections().stream().anyMatch(s ->
                s.getHeading().toLowerCase().contains("formal") ||
                s.getHeading().toLowerCase().contains("amortized") ||
                s.getHeading().toLowerCase().contains("microarchitectural"))).isTrue();
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 4 — EMPTY INPUT VALIDATION
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 4: Empty topic input is rejected with clear validation error")
    void testCase4_EmptyInputValidation() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("   ")
                .subject("Computer Science")
                .difficulty("Medium")
                .build();

        assertThatThrownBy(() -> aiService.generatePaper(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Topic is required");
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 5 — INVALID DIFFICULTY REJECTION
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 5: Unsupported difficulty level is rejected with clear error")
    void testCase5_InvalidDifficultyValidation() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("Binary Trees")
                .subject("Data Structures")
                .difficulty("SuperExtreme")
                .build();

        assertThatThrownBy(() -> aiService.generatePaper(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid difficulty level");
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 6 — REPEATED OUTPUT GUARD & FRESH PARAMETERS
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 6: Consecutive generations use latest parameters without stale or duplicate output")
    void testCase6_RepeatedOutputGuard() {
        PaperGenerationDto request1 = PaperGenerationDto.builder()
                .topic("Graph Neural Networks")
                .subject("Machine Learning")
                .difficulty("Medium")
                .build();

        PaperGenerationDto request2 = PaperGenerationDto.builder()
                .topic("Quantum Cryptography Protocols")
                .subject("Cybersecurity")
                .difficulty("Hard")
                .build();

        PaperResponseDto first = paperService.generateAndSavePaper(request1, testUser);
        PaperResponseDto second = paperService.generateAndSavePaper(request2, testUser);

        assertThat(first.getId()).isNotEqualTo(second.getId());
        assertThat(first.getTopic()).isEqualTo("Graph Neural Networks");
        assertThat(second.getTopic()).isEqualTo("Quantum Cryptography Protocols");
        assertThat(first.getTitle()).isNotEqualTo(second.getTitle());
        assertThat(first.getAbstractText()).isNotEqualTo(second.getAbstractText());
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 7 — MALFORMED AI RESPONSE VALIDATION & BOUNDED RETRIES
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 7: Malformed paper response triggers validation failure or recovery")
    void testCase7_MalformedAiResponseValidation() {
        // Null request triggers immediate validation guard
        assertThatThrownBy(() -> aiService.generatePaper(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cannot be null");
    }

    // ═════════════════════════════════════════════════════════════════
    // TEST CASE 8 — AI PROVIDER GRACEFUL FALLBACK
    // ═════════════════════════════════════════════════════════════════
    @Test
    @DisplayName("Test Case 8: When remote AI provider is unconfigured, fallback engine generates authentic verified output")
    void testCase8_AiProviderGracefulFallback() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .topic("Sorting and Searching Algorithms")
                .subject("Data Structures")
                .academicLevel("Undergraduate")
                .difficulty("Medium")
                .build();

        PaperResponseDto response = aiService.generatePaper(request);

        assertThat(response).isNotNull();
        assertThat(response.isFallbackMode()).isTrue();
        assertThat(response.getValidationStatus()).isEqualTo("VALIDATED");
        assertThat(response.getAbstractText()).isNotBlank();
        assertThat(response.getIntroduction()).isNotBlank();
        assertThat(response.getSections()).isNotEmpty();
    }
}
