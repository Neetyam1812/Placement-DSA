package com.placement.dsa.service;

import com.placement.dsa.entity.DailyChallenge;

import java.time.LocalDate;
import java.util.List;

public interface DailyChallengeService {
    DailyChallenge getTodayChallenge();
    List<DailyChallenge> getAllChallenges();
    DailyChallenge setDailyChallenge(LocalDate date, Long problemId);
}
