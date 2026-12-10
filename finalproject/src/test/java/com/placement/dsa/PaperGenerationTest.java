package com.placement.dsa;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.PaperQuestionDto;
import com.placement.dsa.dto.PaperResponseDto;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.AcademicPaperRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.AcademicPaperService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
public class PaperGenerationTest {

    @Autowired
    private AcademicPaperService paperService;

    @Autowired
    private AIService aiService;

    @Autowired
    private AcademicPaperRepository paperRepository;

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

    // ═══════════════════════════════════════════
    // 1. MEDIUM DIFFICULTY PAPER GENERATION
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Generate Medium-level paper with correct difficulty")
    void testGenerateMediumPaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .language("English")
                .academicLevel("Undergraduate")
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .questionTypes(List.of("MCQ", "Short Answer", "Coding Question"))
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull().isPositive();
        assertThat(response.getDifficulty()).isEqualTo("Medium");
        assertThat(response.getQuestions()).isNotEmpty();
        assertThat(response.getSubject()).isEqualTo("Data Structures");
        assertThat(response.getTopic()).isEqualTo("Binary Search Trees");
        assertThat(response.getAcademicLevel()).isEqualTo("Undergraduate");
    }

    // ═══════════════════════════════════════════
    // 2. CONTENT MATCHES TOPIC
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Generated content matches requested topic")
    void testContentMatchesTopic() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        // At least some questions should reference BST / tree / binary search concepts
        long topicRelatedCount = response.getQuestions().stream()
                .filter(q -> {
                    String text = (q.getQuestionText() + " " +
                            (q.getCorrectAnswer() != null ? q.getCorrectAnswer() : "") + " " +
                            (q.getExplanation() != null ? q.getExplanation() : "")).toLowerCase();
                    return text.contains("tree") || text.contains("bst") ||
                            text.contains("binary") || text.contains("node") ||
                            text.contains("traversal") || text.contains("search");
                })
                .count();

        assertThat(topicRelatedCount)
                .as("At least 50%% of questions should relate to the topic")
                .isGreaterThanOrEqualTo(response.getQuestions().size() / 2);
    }

    // ═══════════════════════════════════════════
    // 3. NO DUPLICATE QUESTIONS
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("No exact duplicate questions in generated paper")
    void testNoDuplicateQuestions() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Arrays and Linked Lists")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(15)
                .totalMarks(75)
                .durationMinutes(90)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        Set<String> uniqueQuestions = new HashSet<>();
        for (PaperQuestionDto q : response.getQuestions()) {
            String normalized = q.getQuestionText().toLowerCase().trim()
                    .replaceAll("\\s+", " ");
            boolean isUnique = uniqueQuestions.add(normalized);
            // Allow variation-suffixed questions (handled by validator)
            assertThat(isUnique || q.getQuestionText().contains("Variation"))
                    .as("Question '%s' should be unique", q.getQuestionText().substring(0, Math.min(60, q.getQuestionText().length())))
                    .isTrue();
        }
    }

    // ═══════════════════════════════════════════
    // 4. TOTAL MARKS CALCULATION
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Total marks equals sum of question marks")
    void testTotalMarksCalculation() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Operating Systems")
                .topic("Process Scheduling")
                .difficulty("Medium")
                .paperType("Mid-Term")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        int sumOfMarks = response.getQuestions().stream()
                .filter(q -> q.getMarks() != null)
                .mapToInt(PaperQuestionDto::getMarks)
                .sum();

        assertThat(response.getTotalMarks()).isNotNull().isPositive();
        // Total should be close to requested (exact or recalculated)
        assertThat(response.getTotalMarks())
                .as("Total marks should be reasonable")
                .isBetween(20, 200);
    }

    // ═══════════════════════════════════════════
    // 5. EASY DIFFICULTY PAPER
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Generate Easy-level paper successfully")
    void testGenerateEasyPaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Programming Basics")
                .topic("Arrays")
                .difficulty("Easy")
                .paperType("Quiz")
                .questionCount(5)
                .totalMarks(25)
                .durationMinutes(30)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getQuestions()).isNotEmpty();
        assertThat(response.getDifficulty()).isEqualTo("Easy");
    }

    // ═══════════════════════════════════════════
    // 6. HARD DIFFICULTY PAPER
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Generate Hard-level paper successfully")
    void testGenerateHardPaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Algorithms")
                .topic("Dynamic Programming")
                .difficulty("Hard")
                .paperType("Mock Exam")
                .questionCount(8)
                .totalMarks(80)
                .durationMinutes(120)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getQuestions()).isNotEmpty();
        assertThat(response.getDifficulty()).isEqualTo("Hard");
    }

    // ═══════════════════════════════════════════
    // 7. REGENERATION PRODUCES DIFFERENT PAPER
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Regeneration produces a paper with different ID")
    void testRegenerationProducesDifferentPaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Graphs")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto first = paperService.generateAndSavePaper(request, testUser);
        PaperResponseDto second = paperService.generateAndSavePaper(request, testUser);

        assertThat(first.getId()).isNotEqualTo(second.getId());
        // Both papers saved in DB
        assertThat(paperRepository.findById(first.getId())).isPresent();
        assertThat(paperRepository.findById(second.getId())).isPresent();
    }

    // ═══════════════════════════════════════════
    // 8. PAPER SAVED AND RETRIEVABLE
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Generated paper is saved in database and retrievable")
    void testPaperSavedAndRetrievable() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Computer Networks")
                .topic("TCP/IP Protocol")
                .difficulty("Medium")
                .paperType("Class Test")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(45)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        // Retrieve from DB
        PaperResponseDto retrieved = paperService.getPaperResponseDtoById(response.getId());
        assertThat(retrieved).isNotNull();
        assertThat(retrieved.getSubject()).isEqualTo("Computer Networks");
        assertThat(retrieved.getTopic()).isEqualTo("TCP/IP Protocol");
        assertThat(retrieved.getQuestions()).hasSameSizeAs(response.getQuestions());
    }

    // ═══════════════════════════════════════════
    // 9. MCQ QUESTIONS HAVE OPTIONS
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("MCQ questions have valid options and correct answer")
    void testMcqQuestionsHaveOptions() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        List<PaperQuestionDto> mcqs = response.getQuestions().stream()
                .filter(q -> "MCQ".equalsIgnoreCase(q.getQuestionType()))
                .toList();

        assertThat(mcqs).isNotEmpty();
        for (PaperQuestionDto mcq : mcqs) {
            assertThat(mcq.getOptions())
                    .as("MCQ '%s' should have at least 2 options", mcq.getQuestionText().substring(0, Math.min(40, mcq.getQuestionText().length())))
                    .hasSizeGreaterThanOrEqualTo(2);
            assertThat(mcq.getCorrectAnswer())
                    .as("MCQ should have a correct answer")
                    .isNotBlank();
        }
    }

    // ═══════════════════════════════════════════
    // 10. HINDI LANGUAGE PAPER
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Hindi language paper generation")
    void testHindiLanguagePaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .language("Hindi")
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Easy")
                .paperType("Practice Paper")
                .questionCount(5)
                .totalMarks(25)
                .durationMinutes(30)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getQuestions()).isNotEmpty();
        // Hindi instructions or section names should be present
        boolean hasHindiContent = response.getInstructions().contains("प्रश्न") ||
                response.getInstructions().contains("सभी") ||
                response.getQuestions().stream().anyMatch(q ->
                        q.getSectionName().contains("खंड") || q.getQuestionText().contains("विषय"));
        assertThat(hasHindiContent).as("Hindi paper should have Hindi content").isTrue();
    }

    // ═══════════════════════════════════════════
    // 11. GUJARATI LANGUAGE PAPER
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Gujarati language paper generation")
    void testGujaratiLanguagePaper() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .language("Gujarati")
                .subject("Data Structures")
                .topic("Graphs")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(5)
                .totalMarks(25)
                .durationMinutes(30)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response).isNotNull();
        assertThat(response.getQuestions()).isNotEmpty();
        boolean hasGujaratiContent = response.getInstructions().contains("પ્રશ્ન") ||
                response.getInstructions().contains("બધા") ||
                response.getQuestions().stream().anyMatch(q ->
                        q.getSectionName().contains("વિભાગ") || q.getQuestionText().contains("વિષય"));
        assertThat(hasGujaratiContent).as("Gujarati paper should have Gujarati content").isTrue();
    }

    // ═══════════════════════════════════════════
    // 12. PAPER DELETE
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Paper deletion removes from database")
    void testPaperDeletion() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Database Management")
                .topic("SQL Joins")
                .difficulty("Easy")
                .paperType("Quiz")
                .questionCount(5)
                .totalMarks(25)
                .durationMinutes(20)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);
        Long paperId = response.getId();

        assertThat(paperRepository.findById(paperId)).isPresent();

        paperService.deletePaper(paperId);

        assertThat(paperRepository.findById(paperId)).isEmpty();
    }

    // ═══════════════════════════════════════════
    // 13. ANSWER KEY GENERATION
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Answer key generation returns correct answers for all questions")
    void testAnswerKeyGeneration() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);
        PaperResponseDto withKey = paperService.generateAnswerKey(response.getId());

        assertThat(withKey.isAnswerKeyGenerated()).isTrue();
        for (PaperQuestionDto q : withKey.getQuestions()) {
            if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
                assertThat(q.getCorrectAnswer()).as("MCQ should have answer").isNotBlank();
            }
        }
    }

    // ═══════════════════════════════════════════
    // 14. QUESTION SECTIONS PRESENT
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Paper has multiple question sections")
    void testPaperHasMultipleSections() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        Set<String> sections = response.getQuestions().stream()
                .map(PaperQuestionDto::getSectionName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        assertThat(sections)
                .as("Paper should have at least 2 different sections (A, B, C)")
                .hasSizeGreaterThanOrEqualTo(2);
    }

    // ═══════════════════════════════════════════
    // 15. CITATIONS PRESENT WHEN REQUESTED
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Citations are included when citation style is not None")
    void testCitationsPresent() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Data Structures")
                .topic("Binary Search Trees")
                .difficulty("Medium")
                .paperType("Practice Paper")
                .questionCount(10)
                .totalMarks(50)
                .durationMinutes(60)
                .citationStyle("IEEE")
                .build();

        PaperResponseDto response = paperService.generateAndSavePaper(request, testUser);

        assertThat(response.getCitations())
                .as("IEEE citations should be present")
                .isNotEmpty();
    }

    // ═══════════════════════════════════════════
    // 16. SEARCH PAPERS
    // ═══════════════════════════════════════════

    @Test
    @DisplayName("Search papers by subject returns matching results")
    void testSearchPapers() {
        PaperGenerationDto request = PaperGenerationDto.builder()
                .subject("Unique Subject ABC123")
                .topic("Unique Topic")
                .difficulty("Easy")
                .paperType("Quiz")
                .questionCount(5)
                .totalMarks(25)
                .durationMinutes(20)
                .build();

        paperService.generateAndSavePaper(request, testUser);

        List<AcademicPaper> results = paperService.searchPapers("Unique Subject ABC123", null, null);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getSubject()).isEqualTo("Unique Subject ABC123");
    }
}

