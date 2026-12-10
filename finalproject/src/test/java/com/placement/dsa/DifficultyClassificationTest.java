package com.placement.dsa;

import com.placement.dsa.entity.AptitudeQuestion;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.DifficultyLevel;
import com.placement.dsa.repository.AptitudeQuestionRepository;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.service.AptitudeService;
import com.placement.dsa.service.ProblemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DifficultyClassificationTest {

    @Autowired
    private DailyProblemRepository problemRepository;

    @Autowired
    private ProblemService problemService;

    @Autowired
    private AptitudeQuestionRepository aptitudeQuestionRepository;

    @Autowired
    private AptitudeService aptitudeService;

    @Test
    @DisplayName("DifficultyLevel enum normalizes various input formats correctly")
    void testDifficultyLevelEnumNormalization() {
        assertEquals(DifficultyLevel.EASY, DifficultyLevel.from("easy"));
        assertEquals(DifficultyLevel.EASY, DifficultyLevel.from("EASY"));
        assertEquals(DifficultyLevel.EASY, DifficultyLevel.from("Beginner"));
        assertEquals(DifficultyLevel.EASY, DifficultyLevel.from("beginner"));

        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from("medium"));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from("MEDIUM"));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from("Intermediate"));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from("INTERMEDIATE"));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from(null));
        assertEquals(DifficultyLevel.MEDIUM, DifficultyLevel.from("unknown_difficulty"));

        assertEquals(DifficultyLevel.HARD, DifficultyLevel.from("hard"));
        assertEquals(DifficultyLevel.HARD, DifficultyLevel.from("HARD"));
        assertEquals(DifficultyLevel.HARD, DifficultyLevel.from("Advanced"));
        assertEquals(DifficultyLevel.HARD, DifficultyLevel.from("expert"));

        assertEquals("Easy", DifficultyLevel.normalize("beginner"));
        assertEquals("Medium", DifficultyLevel.normalize("INTERMEDIATE"));
        assertEquals("Hard", DifficultyLevel.normalize("advanced"));
    }

    @Test
    @DisplayName("Easy filter strictly returns only Easy questions and zero Medium/Hard questions")
    void testEasyFilterExclusivity() {
        List<DailyProblem> easyProblems = problemService.searchProblems(null, "Easy", null);
        assertFalse(easyProblems.isEmpty(), "Easy problems must not be empty");

        for (DailyProblem p : easyProblems) {
            assertTrue("Easy".equalsIgnoreCase(p.getDifficulty()),
                    "Problem '" + p.getTitle() + "' has difficulty '" + p.getDifficulty() + "' but was returned by Easy filter!");
        }
    }

    @Test
    @DisplayName("Medium filter strictly returns only Medium questions")
    void testMediumFilterExclusivity() {
        List<DailyProblem> mediumProblems = problemService.searchProblems(null, "Medium", null);
        assertFalse(mediumProblems.isEmpty(), "Medium problems must not be empty");

        for (DailyProblem p : mediumProblems) {
            assertTrue("Medium".equalsIgnoreCase(p.getDifficulty()),
                    "Problem '" + p.getTitle() + "' has difficulty '" + p.getDifficulty() + "' but was returned by Medium filter!");
        }
    }

    @Test
    @DisplayName("Hard filter returns genuine benchmark Hard problems")
    void testHardFilterExclusivity() {
        List<DailyProblem> hardProblems = problemService.searchProblems(null, "Hard", null);
        assertFalse(hardProblems.isEmpty(), "Hard problems must not be empty (should contain benchmark hard problems)");
        assertTrue(hardProblems.size() >= 3, "Expected at least 3 benchmark Hard problems");

        for (DailyProblem p : hardProblems) {
            assertTrue("Hard".equalsIgnoreCase(p.getDifficulty()),
                    "Problem '" + p.getTitle() + "' has difficulty '" + p.getDifficulty() + "' but was returned by Hard filter!");
        }

        // Verify specific known benchmark Hard problems exist
        boolean hasTrappingRainWater = hardProblems.stream().anyMatch(p -> p.getTitle().contains("Trapping Rain Water"));
        boolean hasMedian = hardProblems.stream().anyMatch(p -> p.getTitle().contains("Median of Two Sorted Arrays"));
        boolean hasWordLadder = hardProblems.stream().anyMatch(p -> p.getTitle().contains("Word Ladder"));

        assertTrue(hasTrappingRainWater, "Trapping Rain Water must be present under Hard");
        assertTrue(hasMedian, "Median of Two Sorted Arrays must be present under Hard");
        assertTrue(hasWordLadder, "Word Ladder must be present under Hard");
    }

    @Test
    @DisplayName("Case-insensitive difficulty filtering works identically for uppercase and lowercase")
    void testCaseInsensitiveRepositoryFiltering() {
        List<DailyProblem> lowerEasy = problemRepository.findByDifficultyIgnoreCase("easy");
        List<DailyProblem> upperEasy = problemRepository.findByDifficultyIgnoreCase("EASY");
        List<DailyProblem> titleEasy = problemRepository.findByDifficultyIgnoreCase("Easy");

        assertEquals(lowerEasy.size(), upperEasy.size());
        assertEquals(upperEasy.size(), titleEasy.size());
    }

    @Test
    @DisplayName("Aptitude test generation respects requested difficulty level")
    void testAptitudeDifficultyFiltering() {
        List<AptitudeQuestion> easyQuestions = aptitudeService.getTestQuestions("Quantitative", 10, "Easy");
        if (!easyQuestions.isEmpty()) {
            for (AptitudeQuestion q : easyQuestions) {
                assertTrue("Easy".equalsIgnoreCase(q.getDifficulty()),
                        "Aptitude question '" + q.getQuestion() + "' should be Easy but is " + q.getDifficulty());
            }
        }
    }
}
