package com.placement.dsa.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.dto.AptitudeResultDto;
import com.placement.dsa.dto.AptitudeSubmissionDto;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.AptitudeQuestionBank;
import com.placement.dsa.service.AptitudeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AptitudeServiceImpl implements AptitudeService {

    private final AptitudeQuestionRepository questionRepository;
    private final AptitudeTestRepository testRepository;
    private final AptitudeResultRepository resultRepository;
    private final StudentProgressRepository progressRepository;
    private final UserQuestionHistoryRepository historyRepository;
    private final AptitudeQuestionBank questionBank;
    private final com.placement.dsa.service.ActivityService activityService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;
    private final TtlCache<Long> questionCountCache = new TtlCache<>(() -> cacheTtlMs);
    private final TtlCache<List<AptitudeTest>> allTestsCache = new TtlCache<>(() -> cacheTtlMs);

    public AptitudeServiceImpl(AptitudeQuestionRepository questionRepository,
                               AptitudeTestRepository testRepository,
                               AptitudeResultRepository resultRepository,
                               StudentProgressRepository progressRepository,
                               UserQuestionHistoryRepository historyRepository,
                               AptitudeQuestionBank questionBank,
                               com.placement.dsa.service.ActivityService activityService) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.resultRepository = resultRepository;
        this.progressRepository = progressRepository;
        this.historyRepository = historyRepository;
        this.questionBank = questionBank;
        this.activityService = activityService;
    }

    @Override
    public List<AptitudeQuestion> getAllQuestions() {
        return questionRepository.findAll();
    }

    @Override
    public long countAllQuestions() {
        Long count = questionCountCache.getOrLoad(questionRepository::count);
        return count != null ? count : 0L;
    }

    @Override
    @Transactional
    public AptitudeQuestion saveQuestion(AptitudeQuestion question) {
        if (question.getDifficulty() != null) {
            question.setDifficulty(normalizeDifficulty(question.getDifficulty()));
        }
        if (question.getCategory() != null) {
            String normalizedCat = normalizeCategory(question.getCategory());
            question.setCategory("Mixed".equals(normalizedCat) ? question.getCategory().trim() : normalizedCat);
        }
        if (question.getCorrectOption() != null) {
            question.setCorrectOption(question.getCorrectOption().trim().toUpperCase());
        }
        if (question.getProvenance() == null || question.getProvenance().isBlank()) {
            question.setProvenance("MANUALLY_CREATED");
        }
        if (question.getValidationStatus() == null || question.getValidationStatus().isBlank()) {
            question.setValidationStatus("VALIDATED");
        }
        AptitudeQuestion saved = questionRepository.save(question);
        questionCountCache.invalidate();
        return saved;
    }

    @Override
    public List<AptitudeQuestion> getQuestionsByCategory(String category) {
        if (category == null || "All".equalsIgnoreCase(category) || "Comprehensive".equalsIgnoreCase(category)) {
            return questionRepository.findAll();
        }
        return questionRepository.findByCategory(category);
    }

    @Override
    public List<AptitudeQuestion> getTestQuestions(String category, int count) {
        return getTestQuestions(category, count, null);
    }

    @Override
    public List<AptitudeQuestion> getTestQuestions(String category, int count, String difficulty) {
        List<AptitudeQuestion> list = new ArrayList<>();
        boolean isComprehensive = category == null || "Comprehensive".equalsIgnoreCase(category) || "All".equalsIgnoreCase(category);

        if (difficulty != null && !difficulty.trim().isEmpty() && !"All".equalsIgnoreCase(difficulty)) {
            String normDiff = DifficultyLevel.normalize(difficulty);
            List<AptitudeQuestion> targeted = isComprehensive
                    ? questionRepository.findByDifficultyIgnoreCase(normDiff)
                    : questionRepository.findByCategoryAndDifficultyIgnoreCase(category, normDiff);
            list.addAll(targeted);
        } else {
            list.addAll(isComprehensive ? questionRepository.findAll() : questionRepository.findByCategory(category));
        }

        Collections.shuffle(list);
        return list.subList(0, Math.min(count, list.size()));
    }

    @Override
    public List<AptitudeTest> getAllTests() {
        return allTestsCache.getOrLoad(() -> List.copyOf(testRepository.findAll()));
    }

    @Override
    public Optional<AptitudeTest> getTestById(Long id) {
        return testRepository.findById(id);
    }

    // ═══════════════════════════════════════════════════════════════
    // DYNAMIC 10-QUESTION EXAMINATION SYSTEM IMPLEMENTATION
    // ═══════════════════════════════════════════════════════════════

    @Override
    @Transactional
    public AptitudeResult startNewDynamicExam(User user, String rawCategory, String rawDifficulty) {
        String category = normalizeCategory(rawCategory);
        String difficulty = normalizeDifficulty(rawDifficulty);

        // 1. Retrieve all questions previously attempted by this student
        List<Long> seenQuestionIds = (user != null && user.getId() != null)
                ? historyRepository.findAttemptedQuestionIdsByUserId(user.getId())
                : Collections.emptyList();
        Set<Long> seenSet = new HashSet<>(seenQuestionIds);

        // 2. Select exactly 10 questions avoiding previous attempts
        List<AptitudeQuestion> selectedQuestions = selectExactly10Questions(category, difficulty, seenSet);

        // 3. Fallback: If bank pool was exhausted, recycle or generate fresh algorithmic questions
        if (selectedQuestions.size() < 10) {
            int needed = 10 - selectedQuestions.size();
            List<AptitudeQuestion> fresh = questionBank.generateFreshAlgorithmicQuestions(category, difficulty, needed);
            for (AptitudeQuestion fq : fresh) {
                AptitudeQuestion saved = questionRepository.save(fq);
                selectedQuestions.add(saved);
            }
        }

        // Final safety guard: ensure strictly 10 questions
        if (selectedQuestions.size() > 10) {
            selectedQuestions = selectedQuestions.subList(0, 10);
        }

        List<Long> questionIds = selectedQuestions.stream().map(AptitudeQuestion::getId).toList();
        String questionIdsJson = "[]";
        try {
            questionIdsJson = objectMapper.writeValueAsString(questionIds);
        } catch (Exception ignored) {}

        LocalDateTime now = LocalDateTime.now();
        int durationMinutes = 15; // default 15 minutes for 10 questions

        AptitudeResult exam = AptitudeResult.builder()
                .user(user)
                .category(getDisplayCategory(category))
                .difficulty(difficulty)
                .totalQuestions(10)
                .startTime(now)
                .expiryTime(now.plusMinutes(durationMinutes))
                .status("IN_PROGRESS")
                .score(0)
                .accuracy(0.0)
                .correctCount(0)
                .wrongCount(0)
                .unansweredCount(10)
                .correctPercentage(0.0)
                .wrongPercentage(0.0)
                .unansweredPercentage(100.0)
                .performanceStatus("FAIL")
                .questionIdsJson(questionIdsJson)
                .markedForReviewJson("[]")
                .userAnswersJson("{}")
                .timeTakenSeconds(0)
                .build();

        AptitudeResult savedExam = resultRepository.save(exam);

        // 4. Record question history for the user
        if (user != null && user.getId() != null) {
            for (Long qId : questionIds) {
                UserQuestionHistory history = UserQuestionHistory.builder()
                        .userId(user.getId())
                        .questionId(qId)
                        .resultId(savedExam.getId())
                        .build();
                historyRepository.save(history);
            }
        }

        return savedExam;
    }

    private List<AptitudeQuestion> selectExactly10Questions(String category, String difficulty, Set<Long> seenSet) {
        List<AptitudeQuestion> selected = new ArrayList<>();
        Set<String> selectedNorms = new HashSet<>();
        Set<Long> selectedIds = new HashSet<>(seenSet);

        if ("Mixed".equalsIgnoreCase(category)) {
            // Balanced mix: 4 Quantitative, 3 Logical, 3 Verbal = exactly 10 questions
            selected.addAll(pickQuestionsForCategory("Quantitative", difficulty, 4, selectedIds, selectedNorms));
            selected.addAll(pickQuestionsForCategory("Logical", difficulty, 3, selectedIds, selectedNorms));
            selected.addAll(pickQuestionsForCategory("Verbal", difficulty, 3, selectedIds, selectedNorms));
        } else {
            selected.addAll(pickQuestionsForCategory(category, difficulty, 10, selectedIds, selectedNorms));
        }

        return selected;
    }

    private List<AptitudeQuestion> pickQuestionsForCategory(String category, String difficulty, int targetCount, Set<Long> seenSet, Set<String> selectedNorms) {
        List<AptitudeQuestion> pool;
        if ("Mixed".equalsIgnoreCase(difficulty)) {
            pool = questionRepository.findByCategoryIgnoreCase(category);
        } else {
            pool = questionRepository.findByCategoryIgnoreCaseAndDifficultyIgnoreCase(category, difficulty);
        }

        if (pool.isEmpty()) {
            pool = questionRepository.findByCategoryIgnoreCase(category);
        }

        // Filter out already attempted questions and normalized text duplicates
        List<AptitudeQuestion> freshUnseen = new ArrayList<>();
        for (AptitudeQuestion q : pool) {
            if (!seenSet.contains(q.getId())) {
                String norm = q.getNormalizedQuestion() != null 
                        ? q.getNormalizedQuestion() 
                        : (q.getQuestion() != null ? q.getQuestion().toLowerCase().replaceAll("[^a-z0-9]", "") : "");
                if (!norm.isEmpty() && !selectedNorms.contains(norm)) {
                    freshUnseen.add(q);
                }
            }
        }

        Collections.shuffle(freshUnseen);
        List<AptitudeQuestion> result = new ArrayList<>();

        for (AptitudeQuestion q : freshUnseen) {
            if (result.size() >= targetCount) break;
            String norm = q.getNormalizedQuestion() != null 
                    ? q.getNormalizedQuestion() 
                    : (q.getQuestion() != null ? q.getQuestion().toLowerCase().replaceAll("[^a-z0-9]", "") : "");
            result.add(q);
            seenSet.add(q.getId());
            selectedNorms.add(norm);
        }

        // If not enough fresh unseen, supplement with fresh algorithmic questions
        if (result.size() < targetCount) {
            int deficit = targetCount - result.size();
            List<AptitudeQuestion> algorithmic = questionBank.generateFreshAlgorithmicQuestions(category, difficulty, deficit * 2);
            for (AptitudeQuestion aq : algorithmic) {
                if (result.size() >= targetCount) break;
                String norm = aq.getQuestion().toLowerCase().replaceAll("[^a-z0-9]", "");
                if (!selectedNorms.contains(norm)) {
                    AptitudeQuestion saved = questionRepository.save(aq);
                    result.add(saved);
                    seenSet.add(saved.getId());
                    selectedNorms.add(norm);
                }
            }
        }

        return result;
    }

    @Override
    public Optional<AptitudeResult> getExamById(Long id) {
        return resultRepository.findById(id);
    }

    @Override
    public List<AptitudeQuestion> getExamQuestions(AptitudeResult exam) {
        if (exam == null || exam.getQuestionIdsJson() == null || exam.getQuestionIdsJson().isBlank()) {
            return Collections.emptyList();
        }

        try {
            List<Long> qIds = objectMapper.readValue(exam.getQuestionIdsJson(), new TypeReference<List<Long>>() {});
            List<AptitudeQuestion> questions = new ArrayList<>();
            for (Long id : qIds) {
                questionRepository.findById(id).ifPresent(questions::add);
            }
            return questions;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional
    public AptitudeResultDto submitExam(Long examId, Map<Long, String> answers, List<Long> markedForReview, int timeElapsed, User user) {
        AptitudeResult exam = resultRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Aptitude Exam not found: " + examId));

        // If already completed, return existing evaluation idempotently
        if ("COMPLETED".equalsIgnoreCase(exam.getStatus())) {
            return getExamResultDetails(examId, user);
        }

        Map<Long, String> safeAnswers = answers != null ? answers : new HashMap<>();
        Set<Long> markedSet = markedForReview != null ? new HashSet<>(markedForReview) : new HashSet<>();
        List<AptitudeQuestion> questions = getExamQuestions(exam);

        int totalQuestions = 10;
        int correctCount = 0;
        int wrongCount = 0;
        int unansweredCount = 0;

        List<AptitudeResultDto.QuestionReviewDto> reviews = new ArrayList<>();
        Map<String, Integer> categoryScores = new HashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            AptitudeQuestion q = questions.get(i);
            String selectedOption = safeAnswers.get(q.getId());
            boolean isAnswered = selectedOption != null && !selectedOption.trim().isEmpty();
            boolean isCorrect = false;

            if (isAnswered) {
                isCorrect = q.getCorrectOption() != null && q.getCorrectOption().equalsIgnoreCase(selectedOption.trim());
                if (isCorrect) {
                    correctCount++;
                    categoryScores.put(q.getCategory(), categoryScores.getOrDefault(q.getCategory(), 0) + 1);
                } else {
                    wrongCount++;
                }
            } else {
                unansweredCount++;
            }

            reviews.add(AptitudeResultDto.QuestionReviewDto.builder()
                    .questionId(q.getId())
                    .questionNumber(i + 1)
                    .question(q.getQuestion())
                    .optionA(q.getOptionA())
                    .optionB(q.getOptionB())
                    .optionC(q.getOptionC())
                    .optionD(q.getOptionD())
                    .selectedOption(selectedOption)
                    .correctOption(q.getCorrectOption())
                    .isCorrect(isCorrect)
                    .isAnswered(isAnswered)
                    .isMarkedForReview(markedSet.contains(q.getId()))
                    .explanation(q.getExplanation() != null ? q.getExplanation() : "Correct option is " + q.getCorrectOption())
                    .category(q.getCategory())
                    .subTopic(q.getSubTopic())
                    .difficulty(q.getDifficulty())
                    .build());
        }

        // Verify mathematical consistency: correct + wrong + unanswered = 10
        int score = correctCount; // +1 mark for correct, 0 for wrong, 0 for unanswered
        double correctPct = (correctCount / 10.0) * 100.0;
        double wrongPct = (wrongCount / 10.0) * 100.0;
        double unansweredPct = (unansweredCount / 10.0) * 100.0;

        // Performance status based on 70% PASS, 50-69% NEEDS_IMPROVEMENT, <50% FAIL
        String performanceStatus = (score >= 7) ? "PASS" : ((score >= 5) ? "NEEDS_IMPROVEMENT" : "FAIL");

        String feedback = switch (performanceStatus) {
            case "PASS" -> "Outstanding achievement! You cleared the placement aptitude benchmark (" + score + "/10).";
            case "NEEDS_IMPROVEMENT" -> "Good attempt! You scored " + score + "/10. Revise key speed formulas and logical patterns to achieve 70%+.";
            default -> "Needs substantial practice. You scored " + score + "/10. Focus on core arithmetic, series patterns, and vocabulary fundamentals.";
        };

        try {
            exam.setUserAnswersJson(objectMapper.writeValueAsString(safeAnswers));
            exam.setMarkedForReviewJson(objectMapper.writeValueAsString(markedSet));
            exam.setCategoryScoresJson(objectMapper.writeValueAsString(categoryScores));
        } catch (Exception ignored) {}

        exam.setScore(score);
        exam.setTotalQuestions(totalQuestions);
        exam.setAccuracy(correctPct);
        exam.setCorrectCount(correctCount);
        exam.setWrongCount(wrongCount);
        exam.setUnansweredCount(unansweredCount);
        exam.setCorrectPercentage(correctPct);
        exam.setWrongPercentage(wrongPct);
        exam.setUnansweredPercentage(unansweredPct);
        exam.setPerformanceStatus(performanceStatus);
        exam.setTimeTakenSeconds(timeElapsed);
        exam.setStatus("COMPLETED");
        exam.setCompletedAt(LocalDateTime.now());

        AptitudeResult savedResult = resultRepository.save(exam);

        // Update student progress dashboard aptitude rating
        if (user != null) {
            progressRepository.findByUserId(user.getId()).ifPresent(progress -> {
                double currentApt = progress.getAptitudeScore() != null ? progress.getAptitudeScore() : 0.0;
                progress.setAptitudeScore(Math.max(currentApt, correctPct));
                double coding = progress.getCodingScore() != null ? progress.getCodingScore() : 0.0;
                double mock = progress.getMockInterviewScore() != null ? progress.getMockInterviewScore() : 0.0;
                double readiness = (coding * 0.5) + (progress.getAptitudeScore() * 0.3) + (mock * 0.2);
                progress.setPlacementReadiness(Math.round(readiness * 10.0) / 10.0);
                progressRepository.save(progress);
            });

            // Track Real Activity
            String cat = exam.getCategory() != null ? exam.getCategory() : "General";
            String title = "Completed Aptitude Test (" + cat + ")";
            String desc = "Scored " + (int)Math.round(correctPct) + "% • " + correctCount + "/" + totalQuestions + " Correct (" + performanceStatus + ")";
            String badgeStatus = "PASS".equalsIgnoreCase(performanceStatus) ? "ACCEPTED" : "COMPLETED";
            activityService.recordActivity(user, "APTITUDE_TEST", title, desc, "bi-lightbulb", badgeStatus, savedResult.getId());
        }

        return AptitudeResultDto.builder()
                .resultId(savedResult.getId())
                .score(score)
                .totalQuestions(totalQuestions)
                .accuracy(correctPct)
                .correctCount(correctCount)
                .wrongCount(wrongCount)
                .unansweredCount(unansweredCount)
                .correctPercentage(correctPct)
                .wrongPercentage(wrongPct)
                .unansweredPercentage(unansweredPct)
                .performanceStatus(performanceStatus)
                .category(savedResult.getCategory())
                .difficulty(savedResult.getDifficulty())
                .startTime(savedResult.getStartTime())
                .completedAt(savedResult.getCompletedAt())
                .timeTakenSeconds(timeElapsed)
                .feedback(feedback)
                .categoryScores(categoryScores)
                .questionReviews(reviews)
                .build();
    }

    @Override
    public AptitudeResultDto getExamResultDetails(Long examId, User user) {
        AptitudeResult exam = resultRepository.findById(examId)
                .orElseThrow(() -> new IllegalArgumentException("Exam result not found: " + examId));

        Map<Long, String> userAnswers = new HashMap<>();
        Set<Long> markedSet = new HashSet<>();
        try {
            if (exam.getUserAnswersJson() != null && !exam.getUserAnswersJson().isBlank()) {
                userAnswers = objectMapper.readValue(exam.getUserAnswersJson(), new TypeReference<Map<Long, String>>() {});
            }
            if (exam.getMarkedForReviewJson() != null && !exam.getMarkedForReviewJson().isBlank()) {
                List<Long> markedList = objectMapper.readValue(exam.getMarkedForReviewJson(), new TypeReference<List<Long>>() {});
                markedSet.addAll(markedList);
            }
        } catch (Exception ignored) {}

        List<AptitudeQuestion> questions = getExamQuestions(exam);
        List<AptitudeResultDto.QuestionReviewDto> reviews = new ArrayList<>();
        Map<String, Integer> categoryScores = new HashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            AptitudeQuestion q = questions.get(i);
            String selectedOption = userAnswers.get(q.getId());
            boolean isAnswered = selectedOption != null && !selectedOption.trim().isEmpty();
            boolean isCorrect = isAnswered && q.getCorrectOption() != null && q.getCorrectOption().equalsIgnoreCase(selectedOption.trim());

            if (isCorrect) {
                categoryScores.put(q.getCategory(), categoryScores.getOrDefault(q.getCategory(), 0) + 1);
            }

            reviews.add(AptitudeResultDto.QuestionReviewDto.builder()
                    .questionId(q.getId())
                    .questionNumber(i + 1)
                    .question(q.getQuestion())
                    .optionA(q.getOptionA())
                    .optionB(q.getOptionB())
                    .optionC(q.getOptionC())
                    .optionD(q.getOptionD())
                    .selectedOption(selectedOption)
                    .correctOption(q.getCorrectOption())
                    .isCorrect(isCorrect)
                    .isAnswered(isAnswered)
                    .isMarkedForReview(markedSet.contains(q.getId()))
                    .explanation(q.getExplanation() != null ? q.getExplanation() : "Correct option is " + q.getCorrectOption())
                    .category(q.getCategory())
                    .subTopic(q.getSubTopic())
                    .difficulty(q.getDifficulty())
                    .build());
        }

        String perf = exam.getPerformanceStatus() != null ? exam.getPerformanceStatus() : "PASS";
        String feedback = switch (perf) {
            case "PASS" -> "Outstanding achievement! You cleared the placement aptitude benchmark (" + exam.getScore() + "/10).";
            case "NEEDS_IMPROVEMENT" -> "Good attempt! You scored " + exam.getScore() + "/10. Revise key speed formulas and logical patterns to achieve 70%+.";
            default -> "Needs practice. Focus on core arithmetic, series patterns, and vocabulary fundamentals.";
        };

        return AptitudeResultDto.builder()
                .resultId(exam.getId())
                .score(exam.getScore())
                .totalQuestions(10)
                .accuracy(exam.getAccuracy() != null ? exam.getAccuracy() : exam.getCorrectPercentage())
                .correctCount(exam.getCorrectCount() != null ? exam.getCorrectCount() : exam.getScore())
                .wrongCount(exam.getWrongCount() != null ? exam.getWrongCount() : (10 - exam.getScore()))
                .unansweredCount(exam.getUnansweredCount() != null ? exam.getUnansweredCount() : 0)
                .correctPercentage(exam.getCorrectPercentage() != null ? exam.getCorrectPercentage() : exam.getAccuracy())
                .wrongPercentage(exam.getWrongPercentage() != null ? exam.getWrongPercentage() : 0.0)
                .unansweredPercentage(exam.getUnansweredPercentage() != null ? exam.getUnansweredPercentage() : 0.0)
                .performanceStatus(perf)
                .category(exam.getCategory())
                .difficulty(exam.getDifficulty())
                .startTime(exam.getStartTime())
                .completedAt(exam.getCompletedAt())
                .timeTakenSeconds(exam.getTimeTakenSeconds())
                .feedback(feedback)
                .categoryScores(categoryScores)
                .questionReviews(reviews)
                .build();
    }

    private String normalizeCategory(String input) {
        if (input == null || input.isBlank()) return "Mixed";
        String lower = input.toLowerCase();
        if (lower.contains("quant")) return "Quantitative";
        if (lower.contains("log") || lower.contains("reason")) return "Logical";
        if (lower.contains("verb")) return "Verbal";
        return "Mixed";
    }

    private String getDisplayCategory(String category) {
        return switch (category) {
            case "Quantitative" -> "Quantitative Aptitude";
            case "Logical" -> "Logical Reasoning (LR)";
            case "Verbal" -> "Verbal Ability";
            default -> "Mixed Aptitude Test";
        };
    }

    private String normalizeDifficulty(String input) {
        if (input == null || input.isBlank()) return "Medium";
        String lower = input.toLowerCase();
        if (lower.contains("easy")) return "Easy";
        if (lower.contains("hard")) return "Hard";
        if (lower.contains("mix")) return "Mixed";
        return "Medium";
    }

    @Override
    @Transactional
    public AptitudeResultDto evaluateAndSaveSubmission(AptitudeSubmissionDto submissionDto, User user) {
        if (submissionDto.getExamId() != null) {
            return submitExam(submissionDto.getExamId(), submissionDto.getAnswers(), submissionDto.getMarkedForReview(),
                    submissionDto.getTimeTakenSeconds(), user);
        }

        // Backward compatibility for legacy testId submissions
        AptitudeResult exam = startNewDynamicExam(user, submissionDto.getCategory(), "Medium");
        return submitExam(exam.getId(), submissionDto.getAnswers(), submissionDto.getMarkedForReview(),
                submissionDto.getTimeTakenSeconds(), user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AptitudeResult> getUserResults(Long userId) {
        return resultRepository.findByUserIdOrderByStartTimeDesc(userId);
    }

    @Override
    public Optional<AptitudeResult> getResultById(Long id) {
        return resultRepository.findById(id);
    }
}

