package com.placement.dsa.service;

import com.placement.dsa.dto.ProgressSummaryDto;
import com.placement.dsa.entity.StudentProgress;

public interface AnalyticsService {
    ProgressSummaryDto getStudentProgressSummary(Long userId);
    StudentProgress getOrCreateProgress(Long userId);
}
