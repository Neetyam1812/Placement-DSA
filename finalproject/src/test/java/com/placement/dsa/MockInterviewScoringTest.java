package com.placement.dsa;

import com.placement.dsa.dto.MockInterviewDto;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.MockInterviewQuestionRepository;
import com.placement.dsa.repository.MockInterviewRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.MockInterviewService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.data.Offset.offset;

@SpringBootTest
@Transactional
public class MockInterviewScoringTest {

    @Autowired
    private MockInterviewService mockInterviewService;

    @Autowired
    private MockInterviewRepository interviewRepository;

    @Autowired
    private MockInterviewQuestionRepository questionRepository;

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
                    .fullName("Student Candidate")
                    .email("student@placementdsa.edu")
                    .build());
        });
    }

    @Test
    @DisplayName("Scenario 1: All Correct Answers -> 100% Correct, 0% Partial, 0% Wrong, PASS")
    void testAllCorrectAnswers() {
        MockInterview interview = mockInterviewService.createMockInterview("Microsoft", "Technical", "Medium", 20, "voice", testUser);
        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId());

        for (MockInterviewQuestion q : questions) {
            q.setStudentAnswer("Optimal algorithm with O(n) time complexity and O(1) space complexity using two pointers and hash table.");
            q.setClassification("CORRECT");
            q.setScore(100.0);
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        assertThat(eval.getCorrectPercentage()).isEqualTo(100.0);
        assertThat(eval.getPartialPercentage()).isEqualTo(0.0);
        assertThat(eval.getWrongPercentage()).isEqualTo(0.0);
        assertThat(eval.getUnansweredQuestions()).isEqualTo(0);
        assertThat(eval.getResult()).isEqualTo("PASS");
        assertThat(eval.getOverallScore()).isGreaterThanOrEqualTo(75.0);
    }

    @Test
    @DisplayName("Scenario 2: All Wrong Answers -> 0% Correct, 0% Partial, 100% Wrong, FAIL")
    void testAllWrongAnswers() {
        MockInterview interview = mockInterviewService.createMockInterview("Amazon", "DSA", "Hard", 20, "voice", testUser);
        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId());

        for (MockInterviewQuestion q : questions) {
            q.setStudentAnswer("I don't know the answer to this question.");
            q.setClassification("INCORRECT");
            q.setScore(0.0);
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        assertThat(eval.getCorrectPercentage()).isEqualTo(0.0);
        assertThat(eval.getPartialPercentage()).isEqualTo(0.0);
        assertThat(eval.getWrongPercentage()).isEqualTo(100.0);
        assertThat(eval.getUnansweredQuestions()).isEqualTo(0);
        assertThat(eval.getResult()).isEqualTo("FAIL");
        assertThat(eval.getOverallScore()).isLessThan(50.0);
    }

    @Test
    @DisplayName("Scenario 3: All Partially Correct Answers -> 0% Correct, 100% Partial, 0% Wrong, NEEDS_IMPROVEMENT")
    void testAllPartiallyCorrectAnswers() {
        MockInterview interview = mockInterviewService.createMockInterview("Google", "Technical", "Medium", 20, "voice", testUser);
        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId());

        for (MockInterviewQuestion q : questions) {
            q.setStudentAnswer("Basic approach with nested loop, but didn't optimize complexity.");
            q.setClassification("PARTIALLY_CORRECT");
            q.setScore(65.0);
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        assertThat(eval.getCorrectPercentage()).isEqualTo(0.0);
        assertThat(eval.getPartialPercentage()).isEqualTo(100.0);
        assertThat(eval.getWrongPercentage()).isEqualTo(0.0);
        assertThat(eval.getUnansweredQuestions()).isEqualTo(0);
        assertThat(eval.getResult()).isEqualTo("NEEDS_IMPROVEMENT");
        assertThat(eval.getOverallScore()).isBetween(50.0, 74.9);
    }

    @Test
    @DisplayName("Scenario 4: Mixed Answers with exact prompt example (60% Correct, 20% Partial, 20% Wrong)")
    void testMixedAnswersExactPercentages() {
        MockInterview interview = mockInterviewService.createMockInterview("TCS", "Technical", "Medium", 20, "voice", testUser);
        // Clear default questions and generate exactly 10 questions to test the exact prompt example
        questionRepository.deleteAll(questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId()));

        for (int i = 1; i <= 10; i++) {
            MockInterviewQuestion q = MockInterviewQuestion.builder()
                    .mockInterview(interview)
                    .questionNumber(i)
                    .questionText("Question " + i)
                    .build();

            if (i <= 6) {
                // 6 Correct
                q.setStudentAnswer("Correct algorithmic solution with O(n) complexity.");
                q.setClassification("CORRECT");
                q.setScore(100.0);
            } else if (i <= 8) {
                // 2 Partially Correct
                q.setStudentAnswer("Partially correct explanation.");
                q.setClassification("PARTIALLY_CORRECT");
                q.setScore(65.0);
            } else {
                // 2 Incorrect
                q.setStudentAnswer("Wrong answer or don't know.");
                q.setClassification("INCORRECT");
                q.setScore(0.0);
            }
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        assertThat(eval.getCorrectPercentage()).isEqualTo(60.0);
        assertThat(eval.getPartialPercentage()).isEqualTo(20.0);
        assertThat(eval.getWrongPercentage()).isEqualTo(20.0);
        assertThat(eval.getCorrectAnswers()).isEqualTo(6);
        assertThat(eval.getPartialAnswers()).isEqualTo(2);
        assertThat(eval.getIncorrectAnswers()).isEqualTo(2);
        assertThat(eval.getUnansweredQuestions()).isEqualTo(0);

        // Sum of the three evaluated percentages must equal 100% within 1% rounding tolerance
        double sum = eval.getCorrectPercentage() + eval.getPartialPercentage() + eval.getWrongPercentage();
        assertThat(sum).isCloseTo(100.0, offset(1.0));
    }

    @Test
    @DisplayName("Scenario 5: Unanswered Questions are tracked separately and not counted as correct")
    void testUnansweredQuestionsHandledSeparately() {
        MockInterview interview = mockInterviewService.createMockInterview("Infosys", "Technical", "Medium", 20, "voice", testUser);
        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId());

        // Answer only the first question correctly, leave the remaining 3 unanswered
        MockInterviewQuestion q1 = questions.get(0);
        q1.setStudentAnswer("First question answered fully and correctly with O(n) complexity.");
        q1.setClassification("CORRECT");
        q1.setScore(100.0);
        questionRepository.save(q1);

        for (int i = 1; i < questions.size(); i++) {
            MockInterviewQuestion q = questions.get(i);
            q.setStudentAnswer(null);
            q.setClassification("UNANSWERED");
            q.setScore(0.0);
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        // Only 1 evaluated question -> evaluated count = 1 -> correct = 100% of evaluated
        assertThat(eval.getQuestionsAttempted()).isEqualTo(1);
        assertThat(eval.getCorrectAnswers()).isEqualTo(1);
        assertThat(eval.getCorrectPercentage()).isEqualTo(100.0);
        // Unanswered count tracked separately
        assertThat(eval.getUnansweredQuestions()).isEqualTo(questions.size() - 1);
    }

    @Test
    @DisplayName("Scenario 6: Zero Evaluated Questions handles division by zero gracefully and reports FAIL")
    void testZeroEvaluatedQuestions() {
        MockInterview interview = mockInterviewService.createMockInterview("Deloitte", "Technical", "Medium", 20, "voice", testUser);
        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interview.getId());

        // All left unanswered
        for (MockInterviewQuestion q : questions) {
            q.setStudentAnswer("");
            q.setClassification("UNANSWERED");
            q.setScore(0.0);
            questionRepository.save(q);
        }

        MockInterviewDto eval = mockInterviewService.finalizeInterview(interview.getId());

        assertThat(eval.getQuestionsAttempted()).isEqualTo(0);
        assertThat(eval.getCorrectPercentage()).isEqualTo(0.0);
        assertThat(eval.getPartialPercentage()).isEqualTo(0.0);
        assertThat(eval.getWrongPercentage()).isEqualTo(0.0);
        assertThat(eval.getUnansweredQuestions()).isEqualTo(questions.size());
        assertThat(eval.getOverallScore()).isEqualTo(0.0);
        assertThat(eval.getResult()).isEqualTo("FAIL");
        assertThat(eval.getFeedback()).contains("Not enough evaluated answers");
    }
}
