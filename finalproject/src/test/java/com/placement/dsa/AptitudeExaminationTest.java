package com.placement.dsa;

import com.placement.dsa.dto.AptitudeResultDto;
import com.placement.dsa.entity.AptitudeQuestion;
import com.placement.dsa.entity.AptitudeResult;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.AptitudeQuestionRepository;
import com.placement.dsa.repository.AptitudeResultRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.AptitudeQuestionBank;
import com.placement.dsa.service.AptitudeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class AptitudeExaminationTest {

    @Autowired
    private AptitudeService aptitudeService;

    @Autowired
    private AptitudeQuestionRepository questionRepository;

    @Autowired
    private AptitudeResultRepository resultRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AptitudeQuestionBank questionBank;

    private User testStudent;

    @BeforeEach
    void setUp() {
        // Ensure the question bank is populated
        if (questionRepository.count() < 90) {
            List<AptitudeQuestion> bank = questionBank.getPredefinedQuestionBank();
            questionRepository.saveAll(bank);
        }

        testStudent = userRepository.findByUsername("student_apt_test").orElseGet(() -> {
            return userRepository.save(User.builder()
                    .username("student_apt_test")
                    .password("password123")
                    .fullName("Aptitude Candidate")
                    .email("apt_student@placementdsa.edu")
                    .build());
        });
    }

    // ═══════════════════════════════════════════════════════════
    // 1. EXACTLY 10 QUESTIONS PER CATEGORY
    // ═══════════════════════════════════════════════════════════

    @Test
    @DisplayName("Logical Reasoning test generates exactly 10 questions")
    void testLogicalReasoningGeneratesExactly10Questions() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Logical Reasoning", "Medium");

        assertThat(exam).isNotNull();
        assertThat(exam.getTotalQuestions()).isEqualTo(10);

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);
        assertThat(questions).hasSize(10);
        for (AptitudeQuestion q : questions) {
            assertThat(q.getCategory()).isEqualToIgnoringCase("Logical");
            assertThat(q.getOptionA()).isNotBlank();
            assertThat(q.getOptionB()).isNotBlank();
            assertThat(q.getOptionC()).isNotBlank();
            assertThat(q.getOptionD()).isNotBlank();
            assertThat(q.getCorrectOption()).isIn("A", "B", "C", "D");
        }
    }

    @Test
    @DisplayName("Verbal Ability test generates exactly 10 questions")
    void testVerbalAbilityGeneratesExactly10Questions() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Verbal Ability", "Easy");

        assertThat(exam).isNotNull();
        assertThat(exam.getTotalQuestions()).isEqualTo(10);

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);
        assertThat(questions).hasSize(10);
        for (AptitudeQuestion q : questions) {
            assertThat(q.getCategory()).isEqualToIgnoringCase("Verbal");
            assertThat(q.getCorrectOption()).isIn("A", "B", "C", "D");
        }
    }

    @Test
    @DisplayName("Quantitative Aptitude test generates exactly 10 questions")
    void testQuantitativeAptitudeGeneratesExactly10Questions() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Quantitative Aptitude", "Medium");

        assertThat(exam).isNotNull();
        assertThat(exam.getTotalQuestions()).isEqualTo(10);

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);
        assertThat(questions).hasSize(10);
        for (AptitudeQuestion q : questions) {
            assertThat(q.getCategory()).isEqualToIgnoringCase("Quantitative");
            assertThat(q.getCorrectOption()).isIn("A", "B", "C", "D");
        }
    }

    @Test
    @DisplayName("Mixed Aptitude test generates balanced 10 questions")
    void testMixedAptitudeGeneratesBalanced10Questions() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Mixed Aptitude Test", "Mixed");

        assertThat(exam).isNotNull();
        assertThat(exam.getTotalQuestions()).isEqualTo(10);

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);
        assertThat(questions).hasSize(10);

        long quantCount = questions.stream().filter(q -> "Quantitative".equalsIgnoreCase(q.getCategory())).count();
        long logicalCount = questions.stream().filter(q -> "Logical".equalsIgnoreCase(q.getCategory())).count();
        long verbalCount = questions.stream().filter(q -> "Verbal".equalsIgnoreCase(q.getCategory())).count();

        assertThat(quantCount + logicalCount + verbalCount).isEqualTo(10);
        assertThat(quantCount).isGreaterThanOrEqualTo(2);
        assertThat(logicalCount).isGreaterThanOrEqualTo(2);
        assertThat(verbalCount).isGreaterThanOrEqualTo(2);
    }

    // ═══════════════════════════════════════════════════════════
    // 2. NEW PAPER EVERY TIME & NO IMMEDIATE REPETITION
    // ═══════════════════════════════════════════════════════════

    @Test
    @DisplayName("Consecutive attempts generate different papers without immediate repetition")
    void testNewPaperEveryTimeAndNoImmediateRepetition() {
        AptitudeResult exam1 = aptitudeService.startNewDynamicExam(testStudent, "Quantitative Aptitude", "Easy");
        List<AptitudeQuestion> questions1 = aptitudeService.getExamQuestions(exam1);
        Set<Long> ids1 = questions1.stream().map(AptitudeQuestion::getId).collect(HashSet::new, Set::add, Set::addAll);

        AptitudeResult exam2 = aptitudeService.startNewDynamicExam(testStudent, "Quantitative Aptitude", "Medium");
        List<AptitudeQuestion> questions2 = aptitudeService.getExamQuestions(exam2);
        Set<Long> ids2 = questions2.stream().map(AptitudeQuestion::getId).collect(HashSet::new, Set::add, Set::addAll);

        assertThat(exam1.getId()).isNotEqualTo(exam2.getId());

        // Questions in attempt 2 should not intersect with attempt 1
        Set<Long> overlap = new HashSet<>(ids1);
        overlap.retainAll(ids2);
        assertThat(overlap).as("Questions in subsequent test should be fresh and unseen").isEmpty();
    }

    // ═══════════════════════════════════════════════════════════
    // 3. SCORING & MATHEMATICAL PERCENTAGE VERIFICATION
    // ═══════════════════════════════════════════════════════════

    @Test
    @DisplayName("All correct answers score 10/10, 100% and PASS")
    void testScoringAllCorrectProduces100PercentAndPass() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Logical Reasoning", "Easy");
        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);

        Map<Long, String> answers = new HashMap<>();
        for (AptitudeQuestion q : questions) {
            answers.put(q.getId(), q.getCorrectOption());
        }

        AptitudeResultDto result = aptitudeService.submitExam(exam.getId(), answers, Collections.emptyList(), 180, testStudent);

        assertThat(result.getScore()).isEqualTo(10);
        assertThat(result.getCorrectCount()).isEqualTo(10);
        assertThat(result.getWrongCount()).isEqualTo(0);
        assertThat(result.getUnansweredCount()).isEqualTo(0);

        assertThat(result.getCorrectPercentage()).isEqualTo(100.0);
        assertThat(result.getWrongPercentage()).isEqualTo(0.0);
        assertThat(result.getUnansweredPercentage()).isEqualTo(0.0);
        assertThat(result.getCorrectPercentage() + result.getWrongPercentage() + result.getUnansweredPercentage()).isEqualTo(100.0);

        assertThat(result.getPerformanceStatus()).isEqualTo("PASS");
    }

    @Test
    @DisplayName("Mixed answers calculate exact percentages summing to 100%")
    void testScoringMixedAnswersProducesExactPercentagesSummingTo100() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Quantitative Aptitude", "Medium");
        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);

        // 6 Correct, 2 Wrong, 2 Unanswered
        Map<Long, String> answers = new HashMap<>();
        for (int i = 0; i < 6; i++) {
            AptitudeQuestion q = questions.get(i);
            answers.put(q.getId(), q.getCorrectOption());
        }
        for (int i = 6; i < 8; i++) {
            AptitudeQuestion q = questions.get(i);
            String wrong = "A".equalsIgnoreCase(q.getCorrectOption()) ? "B" : "A";
            answers.put(q.getId(), wrong);
        }
        // questions 8 and 9 are left unanswered

        AptitudeResultDto result = aptitudeService.submitExam(exam.getId(), answers, List.of(questions.get(2).getId()), 300, testStudent);

        assertThat(result.getScore()).isEqualTo(6);
        assertThat(result.getCorrectCount()).isEqualTo(6);
        assertThat(result.getWrongCount()).isEqualTo(2);
        assertThat(result.getUnansweredCount()).isEqualTo(2);

        assertThat(result.getCorrectPercentage()).isEqualTo(60.0);
        assertThat(result.getWrongPercentage()).isEqualTo(20.0);
        assertThat(result.getUnansweredPercentage()).isEqualTo(20.0);

        // Crucial requirement: percentages sum to 100.0%
        double totalPct = result.getCorrectPercentage() + result.getWrongPercentage() + result.getUnansweredPercentage();
        assertThat(totalPct).isEqualTo(100.0);

        assertThat(result.getPerformanceStatus()).isEqualTo("NEEDS_IMPROVEMENT");
    }

    @Test
    @DisplayName("All unanswered answers score 0/10, 0% and FAIL")
    void testScoringAllUnansweredProduces0ScoreAndFail() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Verbal Ability", "Hard");

        AptitudeResultDto result = aptitudeService.submitExam(exam.getId(), Collections.emptyMap(), Collections.emptyList(), 60, testStudent);

        assertThat(result.getScore()).isEqualTo(0);
        assertThat(result.getCorrectCount()).isEqualTo(0);
        assertThat(result.getWrongCount()).isEqualTo(0);
        assertThat(result.getUnansweredCount()).isEqualTo(10);

        assertThat(result.getCorrectPercentage()).isEqualTo(0.0);
        assertThat(result.getWrongPercentage()).isEqualTo(0.0);
        assertThat(result.getUnansweredPercentage()).isEqualTo(100.0);
        assertThat(result.getCorrectPercentage() + result.getWrongPercentage() + result.getUnansweredPercentage()).isEqualTo(100.0);

        assertThat(result.getPerformanceStatus()).isEqualTo("FAIL");
    }

    // ═══════════════════════════════════════════════════════════
    // 4. TIMER & EXAM METADATA
    // ═══════════════════════════════════════════════════════════

    @Test
    @DisplayName("Exam initializes with 15-minute timer duration on backend")
    void testExamTimerInitialization() {
        AptitudeResult exam = aptitudeService.startNewDynamicExam(testStudent, "Mixed Aptitude Test", "Medium");

        assertThat(exam.getStartTime()).isNotNull();
        assertThat(exam.getExpiryTime()).isNotNull();

        long diffMinutes = Duration.between(exam.getStartTime(), exam.getExpiryTime()).toMinutes();
        assertThat(diffMinutes).isEqualTo(15);
        assertThat(exam.getStatus()).isEqualTo("IN_PROGRESS");
    }

    // ═══════════════════════════════════════════════════════════
    // 5. EXAM HISTORY PERSISTENCE
    // ═══════════════════════════════════════════════════════════

    @Test
    @DisplayName("Exam attempts persist in history and never overwrite earlier records")
    void testExamHistoryPersistence() {
        AptitudeResult exam1 = aptitudeService.startNewDynamicExam(testStudent, "Logical Reasoning", "Easy");
        aptitudeService.submitExam(exam1.getId(), Collections.emptyMap(), Collections.emptyList(), 45, testStudent);

        AptitudeResult exam2 = aptitudeService.startNewDynamicExam(testStudent, "Quantitative Aptitude", "Medium");
        aptitudeService.submitExam(exam2.getId(), Collections.emptyMap(), Collections.emptyList(), 60, testStudent);

        List<AptitudeResult> history = aptitudeService.getUserResults(testStudent.getId());
        assertThat(history).hasSizeGreaterThanOrEqualTo(2);
        assertThat(history.stream().anyMatch(h -> h.getId().equals(exam1.getId()))).isTrue();
        assertThat(history.stream().anyMatch(h -> h.getId().equals(exam2.getId()))).isTrue();
    }
}
