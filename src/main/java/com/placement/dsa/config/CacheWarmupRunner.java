package com.placement.dsa.config;

import com.placement.dsa.service.AdminService;
import com.placement.dsa.service.AptitudeService;
import com.placement.dsa.service.CompanyService;
import com.placement.dsa.service.DailyChallengeService;
import com.placement.dsa.service.ProblemService;
import com.placement.dsa.service.SystemSettingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Warms read-mostly catalog caches asynchronously once the application starts
 * so the very first user click opens immediately without waiting on remote DB roundtrips.
 * Disabled automatically when app.cache.ttl-ms <= 0 (such as in automated tests).
 */
@Component
public class CacheWarmupRunner {

    private static final Logger log = LoggerFactory.getLogger(CacheWarmupRunner.class);

    private final SystemSettingService systemSettingService;
    private final CompanyService companyService;
    private final ProblemService problemService;
    private final DailyChallengeService dailyChallengeService;
    private final AptitudeService aptitudeService;
    private final AdminService adminService;

    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;

    public CacheWarmupRunner(SystemSettingService systemSettingService,
                             CompanyService companyService,
                             ProblemService problemService,
                             DailyChallengeService dailyChallengeService,
                             AptitudeService aptitudeService,
                             AdminService adminService) {
        this.systemSettingService = systemSettingService;
        this.companyService = companyService;
        this.problemService = problemService;
        this.dailyChallengeService = dailyChallengeService;
        this.aptitudeService = aptitudeService;
        this.adminService = adminService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmCatalogCaches() {
        if (cacheTtlMs <= 0L) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            long start = System.currentTimeMillis();
            try {
                systemSettingService.getGlobalBanner();
                companyService.getAllCompanies();
                problemService.getPublishedProblems();
                problemService.getAllTopics();
                dailyChallengeService.getTodayChallenge();
                aptitudeService.getAllTests();
                aptitudeService.countAllQuestions();
                adminService.getPlatformStatistics();
                log.debug("Catalog caches warmed in {} ms", System.currentTimeMillis() - start);
            } catch (Exception e) {
                log.debug("Non-fatal cache warmup skipped: {}", e.getMessage());
            }
        });
    }
}
