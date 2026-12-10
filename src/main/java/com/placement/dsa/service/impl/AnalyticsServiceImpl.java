package com.placement.dsa.service.impl;

import com.placement.dsa.dto.ProgressSummaryDto;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final StudentProgressRepository progressRepository;
    private final SubmissionRepository submissionRepository;
    private final AptitudeResultRepository aptitudeResultRepository;
    private final AcademicPaperRepository paperRepository;
    private final MockInterviewRepository mockInterviewRepository;
    private final UserRepository userRepository;
    private final PlatformTransactionManager transactionManager;

    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;

    private final ConcurrentHashMap<Long, TtlCache<ProgressSummaryDto>> progressCache = new ConcurrentHashMap<>();

    public AnalyticsServiceImpl(StudentProgressRepository progressRepository,
                                SubmissionRepository submissionRepository,
                                AptitudeResultRepository aptitudeResultRepository,
                                AcademicPaperRepository paperRepository,
                                MockInterviewRepository mockInterviewRepository,
                                UserRepository userRepository,
                                @Nullable PlatformTransactionManager transactionManager) {
        this.progressRepository = progressRepository;
        this.submissionRepository = submissionRepository;
        this.aptitudeResultRepository = aptitudeResultRepository;
        this.paperRepository = paperRepository;
        this.mockInterviewRepository = mockInterviewRepository;
        this.userRepository = userRepository;
        this.transactionManager = transactionManager;
    }

    @EventListener
    public void onUserProgressInvalidated(UserProgressInvalidatedEvent event) {
        if (event != null && event.userId() != null) {
            TtlCache<ProgressSummaryDto> cache = progressCache.get(event.userId());
            if (cache != null) {
                cache.invalidate();
            }
        }
    }

    @Override
    @Transactional
    public StudentProgress getOrCreateProgress(Long userId) {
        return progressRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId).orElse(null);
            StudentProgress sp = StudentProgress.builder()
                    .user(user)
                    .problemsSolved(0)
                    .problemsAttempted(0)
                    .streakDays(0)
                    .accuracyPercent(0.0)
                    .codingScore(0.0)
                    .aptitudeScore(0.0)
                    .mockInterviewScore(0.0)
                    .placementReadiness(0.0)
                    .strongTopics("")
                    .weakTopics("")
                    .build();
            return progressRepository.save(sp);
        });
    }

    @Override
    public ProgressSummaryDto getStudentProgressSummary(Long userId) {
        if (userId == null) {
            return computeStudentProgressSummary(null);
        }
        return progressCache
                .computeIfAbsent(userId, id -> new TtlCache<>(() -> Math.min(cacheTtlMs, 60_000L)))
                .getOrLoad(() -> {
                    if (transactionManager != null && !TransactionSynchronizationManager.isActualTransactionActive()) {
                        TransactionTemplate readTx = new TransactionTemplate(transactionManager);
                        readTx.setReadOnly(true);
                        return readTx.execute(status -> computeStudentProgressSummary(userId));
                    }
                    return computeStudentProgressSummary(userId);
                });
    }

    private ProgressSummaryDto computeStudentProgressSummary(Long userId) {
        List<Submission> userSubs = submissionRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        List<AptitudeResult> allAptitude = aptitudeResultRepository.findByUserIdOrderByCompletedAtDesc(userId);
        List<MockInterview> allInterviews = mockInterviewRepository.findByUserIdOrderByDateDesc(userId);
        long papersCount = paperRepository.countByCreatedById(userId);

        // 1. Coding Submissions Metrics (scoped strictly to userId)
        long totalSubmissions = userSubs.size();
        long acceptedSubmissions = 0;

        Set<Long> attemptedProblemIds = new HashSet<>();
        Set<Long> solvedProblemIds = new HashSet<>();

        Map<Long, String> solvedDifficultyById = new LinkedHashMap<>();
        Map<Long, String> attemptedDifficultyById = new LinkedHashMap<>();

        Map<String, Set<Long>> topicAttemptedIds = new LinkedHashMap<>();
        Map<String, Set<Long>> topicSolvedIds = new LinkedHashMap<>();
        Map<String, Integer> topicSubCount = new LinkedHashMap<>();
        Map<String, Integer> topicAccCount = new LinkedHashMap<>();

        for (Submission sub : userSubs) {
            if (sub.getProblem() == null || sub.getProblem().getId() == null) {
                continue;
            }
            Long probId = sub.getProblem().getId();
            String diff = DifficultyLevel.normalize(sub.getProblem().getDifficulty());
            String topic = (sub.getProblem().getTopic() != null && !sub.getProblem().getTopic().isBlank())
                    ? sub.getProblem().getTopic().trim()
                    : "General";
            boolean accepted = "ACCEPTED".equalsIgnoreCase(sub.getStatus());

            attemptedProblemIds.add(probId);
            attemptedDifficultyById.putIfAbsent(probId, diff);

            topicAttemptedIds.computeIfAbsent(topic, k -> new HashSet<>()).add(probId);
            topicSubCount.merge(topic, 1, Integer::sum);

            if (accepted) {
                acceptedSubmissions++;
                solvedProblemIds.add(probId);
                solvedDifficultyById.putIfAbsent(probId, diff);
                topicSolvedIds.computeIfAbsent(topic, k -> new HashSet<>()).add(probId);
                topicAccCount.merge(topic, 1, Integer::sum);
            }
        }

        int problemsAttempted = attemptedProblemIds.size();
        int problemsSolved = solvedProblemIds.size();
        double successRate = totalSubmissions > 0
                ? round1((acceptedSubmissions * 100.0) / totalSubmissions)
                : 0.0;

        // 2. Easy / Medium / Hard Breakdown
        Map<String, Integer> diffSolved = new LinkedHashMap<>();
        diffSolved.put("Easy", 0);
        diffSolved.put("Medium", 0);
        diffSolved.put("Hard", 0);
        for (String d : solvedDifficultyById.values()) {
            diffSolved.merge(d, 1, Integer::sum);
        }

        Map<String, Integer> diffAttempted = new LinkedHashMap<>();
        diffAttempted.put("Easy", 0);
        diffAttempted.put("Medium", 0);
        diffAttempted.put("Hard", 0);
        for (String d : attemptedDifficultyById.values()) {
            diffAttempted.merge(d, 1, Integer::sum);
        }

        // 3. Topic Mastery & Strongest / Weakest Topics
        Map<String, Integer> topicMastery = new LinkedHashMap<>();
        for (String topic : topicAttemptedIds.keySet()) {
            int attemptedInTopic = topicAttemptedIds.get(topic).size();
            int solvedInTopic = topicSolvedIds.getOrDefault(topic, Collections.emptySet()).size();
            int subCnt = topicSubCount.getOrDefault(topic, 0);
            int accCnt = topicAccCount.getOrDefault(topic, 0);

            double solveRatio = attemptedInTopic > 0 ? (solvedInTopic * 100.0) / attemptedInTopic : 0.0;
            double accRatio = subCnt > 0 ? (accCnt * 100.0) / subCnt : 0.0;
            int mastery = (int) Math.min(100L, Math.round(solveRatio * 0.7 + accRatio * 0.3));
            topicMastery.put(topic, mastery);
        }

        List<Map.Entry<String, Integer>> sortedTopics = new ArrayList<>(topicMastery.entrySet());
        sortedTopics.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        List<String> strongestTopics = new ArrayList<>();
        List<String> weakestTopics = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : sortedTopics) {
            if (entry.getValue() >= 70 && strongestTopics.size() < 4) {
                strongestTopics.add(entry.getKey() + " (" + entry.getValue() + "%)");
            }
        }
        List<Map.Entry<String, Integer>> ascTopics = new ArrayList<>(topicMastery.entrySet());
        ascTopics.sort(Map.Entry.comparingByValue());
        for (Map.Entry<String, Integer> entry : ascTopics) {
            if (entry.getValue() < 75 && weakestTopics.size() < 4) {
                weakestTopics.add(entry.getKey() + " (" + entry.getValue() + "%)");
            }
        }

        // 4. Completed Aptitude Assessments & Scores
        List<AptitudeResult> completedAptitude = allAptitude.stream()
                .filter(r -> !"IN_PROGRESS".equalsIgnoreCase(r.getStatus()))
                .filter(r -> r.getCompletedAt() != null || "COMPLETED".equalsIgnoreCase(r.getStatus()) || "EXPIRED".equalsIgnoreCase(r.getStatus()))
                .toList();

        long aptitudeTestsCount = completedAptitude.size();
        double averageAptitudeScore = 0.0;
        double bestAptitudeScore = 0.0;
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        List<ProgressSummaryDto.AptitudeScoreSummaryDto> recentAptitudeDtos = new ArrayList<>();

        if (!completedAptitude.isEmpty()) {
            double sum = 0.0;
            for (AptitudeResult res : completedAptitude) {
                double pct = res.getAccuracy() != null
                        ? res.getAccuracy()
                        : (res.getTotalQuestions() != null && res.getTotalQuestions() > 0 && res.getScore() != null
                            ? (res.getScore() * 100.0) / res.getTotalQuestions()
                            : 0.0);
                double roundedPct = round1(pct);
                sum += roundedPct;
                if (roundedPct > bestAptitudeScore) {
                    bestAptitudeScore = roundedPct;
                }
                if (recentAptitudeDtos.size() < 8) {
                    recentAptitudeDtos.add(ProgressSummaryDto.AptitudeScoreSummaryDto.builder()
                            .id(res.getId())
                            .category(res.getCategory() != null ? res.getCategory() : "Mixed Aptitude")
                            .difficulty(res.getDifficulty() != null ? res.getDifficulty() : "Medium")
                            .score(res.getScore() != null ? res.getScore() : 0)
                            .totalQuestions(res.getTotalQuestions() != null ? res.getTotalQuestions() : 10)
                            .accuracy(roundedPct)
                            .performanceStatus(res.getPerformanceStatus() != null ? res.getPerformanceStatus() : "COMPLETED")
                            .completedAtLabel(res.getCompletedAt() != null ? res.getCompletedAt().format(dateFmt) : "Recent")
                            .build());
                }
            }
            averageAptitudeScore = round1(sum / completedAptitude.size());
        }

        // 5. Completed Mock Interviews Score
        List<MockInterview> completedInterviews = allInterviews.stream()
                .filter(mi -> mi.getOverallScore() != null && ("COMPLETED".equalsIgnoreCase(mi.getStatus()) || mi.getOverallScore() > 0))
                .toList();
        double mockScore = completedInterviews.isEmpty() ? 0.0
                : round1(completedInterviews.stream().mapToDouble(MockInterview::getOverallScore).average().orElse(0.0));

        // 6. Weekly Learning Activity (last 7 calendar days including today)
        LocalDate today = LocalDate.now();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("EEE");
        Map<LocalDate, int[]> dailyCounts = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyCounts.put(today.minusDays(i), new int[]{0, 0});
        }

        Set<LocalDate> allActiveDates = new HashSet<>();
        Map<LocalDate, List<Double>> timelineScoresByDate = new TreeMap<>();
        Map<LocalDate, Integer> timelineCountByDate = new TreeMap<>();

        for (Submission sub : userSubs) {
            if (sub.getSubmittedAt() == null) continue;
            LocalDate d = sub.getSubmittedAt().toLocalDate();
            allActiveDates.add(d);
            boolean acc = "ACCEPTED".equalsIgnoreCase(sub.getStatus());
            if (dailyCounts.containsKey(d)) {
                dailyCounts.get(d)[0]++;
                if (acc) dailyCounts.get(d)[1]++;
            }
            timelineScoresByDate.computeIfAbsent(d, k -> new ArrayList<>()).add(acc ? 100.0 : 0.0);
            timelineCountByDate.merge(d, 1, Integer::sum);
        }

        for (AptitudeResult res : completedAptitude) {
            LocalDate d = res.getCompletedAt() != null
                    ? res.getCompletedAt().toLocalDate()
                    : (res.getStartTime() != null ? res.getStartTime().toLocalDate() : null);
            if (d == null) continue;
            allActiveDates.add(d);
            double pct = res.getAccuracy() != null ? res.getAccuracy() : 0.0;
            if (dailyCounts.containsKey(d)) {
                dailyCounts.get(d)[0]++;
                if ("PASS".equalsIgnoreCase(res.getPerformanceStatus()) || pct >= 50.0) {
                    dailyCounts.get(d)[1]++;
                }
            }
            timelineScoresByDate.computeIfAbsent(d, k -> new ArrayList<>()).add(pct);
            timelineCountByDate.merge(d, 1, Integer::sum);
        }

        for (MockInterview mi : completedInterviews) {
            if (mi.getDate() != null) {
                allActiveDates.add(mi.getDate().toLocalDate());
            }
        }

        List<ProgressSummaryDto.DailyActivityDto> weekly = new ArrayList<>();
        for (Map.Entry<LocalDate, int[]> entry : dailyCounts.entrySet()) {
            weekly.add(ProgressSummaryDto.DailyActivityDto.builder()
                    .day(entry.getKey().format(dayFmt))
                    .submissionsCount(entry.getValue()[0])
                    .solvedCount(entry.getValue()[1])
                    .build());
        }

        // 7. Progress Over Time Timeline
        DateTimeFormatter timelineFmt = DateTimeFormatter.ofPattern("MMM dd");
        List<ProgressSummaryDto.ProgressPointDto> timeline = new ArrayList<>();
        List<LocalDate> sortedDates = new ArrayList<>(timelineScoresByDate.keySet());
        if (sortedDates.size() > 10) {
            sortedDates = sortedDates.subList(sortedDates.size() - 10, sortedDates.size());
        }
        for (LocalDate d : sortedDates) {
            List<Double> scores = timelineScoresByDate.get(d);
            double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            timeline.add(ProgressSummaryDto.ProgressPointDto.builder()
                    .dateLabel(d.format(timelineFmt))
                    .score(round1(avg))
                    .submissionsCount(timelineCountByDate.getOrDefault(d, 0))
                    .build());
        }

        // 8. Streak Calculation from real active dates
        int streakDays = computeRealStreak(allActiveDates, today);

        // 9. Overall Coding Score & Placement Readiness (Zero fake baseline)
        double codingScore = problemsSolved == 0 ? 0.0
                : Math.min(100.0, round1(problemsSolved * 6.0 + successRate * 0.4));
        double readiness = round1((codingScore * 0.5) + (averageAptitudeScore * 0.3) + (mockScore * 0.2));

        boolean hasCodingData = totalSubmissions > 0;
        boolean hasAptitudeData = aptitudeTestsCount > 0;
        boolean hasSufficientData = hasCodingData || hasAptitudeData || !completedInterviews.isEmpty();

        // 10. Suggested Improvement Areas & Recommendations (Strictly Data-Driven)
        List<String> improvementAreas = new ArrayList<>();
        List<ProgressSummaryDto.StudyRecommendationDto> recommendations = new ArrayList<>();
        int dayCounter = 1;

        if (!weakestTopics.isEmpty()) {
            for (String wt : weakestTopics) {
                String cleanTopic = wt.replaceAll("\\s*\\(\\d+%\\)$", "");
                improvementAreas.add("Practice " + cleanTopic + " problems — current mastery: " + wt + ".");
                if (recommendations.size() < 3) {
                    recommendations.add(ProgressSummaryDto.StudyRecommendationDto.builder()
                            .dayNumber(dayCounter++)
                            .topic(cleanTopic)
                            .title("Strengthen " + cleanTopic)
                            .description("Review core patterns and solve 2–3 targeted problems in " + cleanTopic + ".")
                            .actionType("Practice")
                            .build());
                }
            }
        }
        if (hasCodingData && successRate < 60.0) {
            improvementAreas.add("Coding acceptance rate is " + successRate + "%. Trace edge cases and dry-run before submitting.");
            recommendations.add(ProgressSummaryDto.StudyRecommendationDto.builder()
                    .dayNumber(dayCounter++)
                    .topic("Edge Case Testing")
                    .title("Improve First-Pass Accuracy")
                    .description("Use sample runs and progressive hints to catch boundary bugs before submitting.")
                    .actionType("Review")
                    .build());
        }
        if (hasCodingData && diffSolved.get("Medium") == 0 && diffSolved.get("Hard") == 0) {
            improvementAreas.add("All solved coding problems so far are Easy. Step up to Medium problems to build interview stamina.");
            recommendations.add(ProgressSummaryDto.StudyRecommendationDto.builder()
                    .dayNumber(dayCounter++)
                    .topic("Medium Complexity")
                    .title("Attempt Medium Problems")
                    .description("Transition from Easy warmups to Medium interview challenges.")
                    .actionType("Practice")
                    .build());
        }
        if (hasAptitudeData && averageAptitudeScore < 65.0) {
            improvementAreas.add("Average aptitude score is " + averageAptitudeScore + "%. Review step-by-step explanations after tests.");
            recommendations.add(ProgressSummaryDto.StudyRecommendationDto.builder()
                    .dayNumber(dayCounter++)
                    .topic("Aptitude Speed & Accuracy")
                    .title("Targeted Aptitude Drill")
                    .description("Revisit missed quantitative and logical questions from recent test reviews.")
                    .actionType("Mock Test")
                    .build());
        }

        return ProgressSummaryDto.builder()
                .problemsSolved(problemsSolved)
                .problemsAttempted(problemsAttempted)
                .totalSubmissionsCount(totalSubmissions)
                .acceptedSubmissionsCount(acceptedSubmissions)
                .streakDays(streakDays)
                .accuracyPercent(successRate)
                .codingScore(codingScore)
                .aptitudeScore(averageAptitudeScore)
                .averageAptitudeScore(averageAptitudeScore)
                .bestAptitudeScore(bestAptitudeScore)
                .mockInterviewScore(mockScore)
                .placementReadiness(readiness)
                .papersGeneratedCount(papersCount)
                .aptitudeTestsCount(aptitudeTestsCount)
                .hasCodingData(hasCodingData)
                .hasAptitudeData(hasAptitudeData)
                .hasSufficientData(hasSufficientData)
                .topicMastery(topicMastery)
                .difficultyBreakdown(diffSolved)
                .difficultyAttempted(diffAttempted)
                .strongestTopics(strongestTopics)
                .weakestTopics(weakestTopics)
                .improvementAreas(improvementAreas)
                .weeklyActivity(weekly)
                .progressTimeline(timeline)
                .recentAptitudeResults(recentAptitudeDtos)
                .recommendations(recommendations)
                .build();
    }

    private int computeRealStreak(Set<LocalDate> activeDates, LocalDate today) {
        if (activeDates == null || activeDates.isEmpty()) {
            return 0;
        }
        LocalDate cursor = activeDates.contains(today) ? today : today.minusDays(1);
        if (!activeDates.contains(cursor)) {
            return 0;
        }
        int streak = 0;
        while (activeDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
