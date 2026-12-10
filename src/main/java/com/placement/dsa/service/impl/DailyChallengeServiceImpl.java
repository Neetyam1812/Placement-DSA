package com.placement.dsa.service.impl;

import com.placement.dsa.entity.DailyChallenge;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.repository.DailyChallengeRepository;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.service.DailyChallengeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyChallengeServiceImpl implements DailyChallengeService {

    private record DatedChallenge(LocalDate date, DailyChallenge challenge) {}

    private final DailyChallengeRepository dailyChallengeRepository;
    private final DailyProblemRepository problemRepository;
    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;
    private final TtlCache<DatedChallenge> todayChallengeCache = new TtlCache<>(() -> cacheTtlMs);

    public DailyChallengeServiceImpl(DailyChallengeRepository dailyChallengeRepository,
                                     DailyProblemRepository problemRepository) {
        this.dailyChallengeRepository = dailyChallengeRepository;
        this.problemRepository = problemRepository;
    }

    @Override
    public DailyChallenge getTodayChallenge() {
        LocalDate today = LocalDate.now();
        DatedChallenge cached = todayChallengeCache.getOrLoad(() -> {
            DailyChallenge challenge = dailyChallengeRepository.findByChallengeDate(today)
                    .or(() -> dailyChallengeRepository.findFirstByActiveTrueOrderByChallengeDateDesc())
                    .orElseGet(() -> createFallbackChallenge(today));
            return challenge != null ? new DatedChallenge(today, challenge) : null;
        });
        if (cached != null && today.equals(cached.date())) {
            return cached.challenge();
        }
        todayChallengeCache.invalidate();
        return dailyChallengeRepository.findByChallengeDate(today)
                .or(() -> dailyChallengeRepository.findFirstByActiveTrueOrderByChallengeDateDesc())
                .orElseGet(() -> createFallbackChallenge(today));
    }

    private DailyChallenge createFallbackChallenge(LocalDate today) {
        List<DailyProblem> problems = problemRepository.findPublishedProblems();
        if (problems.isEmpty()) {
            problems = problemRepository.findAllWithCompanies();
        }
        if (problems.isEmpty()) {
            return null;
        }
        DailyChallenge dc = DailyChallenge.builder()
                .challengeDate(today)
                .problem(problems.get(0))
                .dayNumber(24)
                .active(true)
                .build();
        return dailyChallengeRepository.save(dc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyChallenge> getAllChallenges() {
        return dailyChallengeRepository.findAllByOrderByChallengeDateDesc();
    }

    @Override
    @Transactional
    public DailyChallenge setDailyChallenge(LocalDate date, Long problemId) {
        DailyProblem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found: " + problemId));

        DailyChallenge dc = dailyChallengeRepository.findByChallengeDate(date)
                .orElse(DailyChallenge.builder().challengeDate(date).build());

        dc.setProblem(problem);
        dc.setActive(true);
        DailyChallenge saved = dailyChallengeRepository.save(dc);
        todayChallengeCache.invalidate();
        return saved;
    }
}

