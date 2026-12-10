package com.placement.dsa.service.impl;

import com.placement.dsa.entity.DailyChallenge;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.repository.DailyChallengeRepository;
import com.placement.dsa.repository.DailyProblemRepository;
import com.placement.dsa.service.DailyChallengeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyChallengeServiceImpl implements DailyChallengeService {

    private final DailyChallengeRepository dailyChallengeRepository;
    private final DailyProblemRepository problemRepository;

    public DailyChallengeServiceImpl(DailyChallengeRepository dailyChallengeRepository,
                                     DailyProblemRepository problemRepository) {
        this.dailyChallengeRepository = dailyChallengeRepository;
        this.problemRepository = problemRepository;
    }

    @Override
    @Transactional
    public DailyChallenge getTodayChallenge() {
        LocalDate today = LocalDate.now();
        return dailyChallengeRepository.findByChallengeDate(today)
                .orElseGet(() -> {
                    // Fallback to active challenge or first problem
                    return dailyChallengeRepository.findFirstByActiveTrueOrderByChallengeDateDesc()
                            .orElseGet(() -> {
                                List<DailyProblem> problems = problemRepository.findAll();
                                if (problems.isEmpty()) {
                                    return null;
                                }
                                DailyProblem p = problems.get(0);
                                DailyChallenge dc = DailyChallenge.builder()
                                        .challengeDate(today)
                                        .problem(p)
                                        .dayNumber(24)
                                        .active(true)
                                        .build();
                                return dailyChallengeRepository.save(dc);
                            });
                });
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
        return dailyChallengeRepository.save(dc);
    }
}

