package com.placement.dsa.service.impl;

import com.placement.dsa.dto.UserActivityDto;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.ActivityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {

    private final UserActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final SubmissionRepository submissionRepository;
    private final AptitudeResultRepository aptitudeResultRepository;
    private final MockInterviewRepository mockInterviewRepository;
    private final AcademicPaperRepository paperRepository;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    public ActivityServiceImpl(UserActivityRepository activityRepository,
                               UserRepository userRepository,
                               SubmissionRepository submissionRepository,
                               AptitudeResultRepository aptitudeResultRepository,
                               MockInterviewRepository mockInterviewRepository,
                               AcademicPaperRepository paperRepository) {
        this.activityRepository = activityRepository;
        this.userRepository = userRepository;
        this.submissionRepository = submissionRepository;
        this.aptitudeResultRepository = aptitudeResultRepository;
        this.mockInterviewRepository = mockInterviewRepository;
        this.paperRepository = paperRepository;
    }

    @Override
    @Transactional
    public void recordActivity(User user, String activityType, String title, String description, String icon, String status, Long relatedEntityId) {
        if (user == null || user.getId() == null) {
            return;
        }

        UserActivity activity = UserActivity.builder()
                .user(user)
                .activityType(activityType)
                .title(title)
                .description(description)
                .icon(icon != null ? icon : "bi-activity")
                .status(status != null ? status : "COMPLETED")
                .relatedEntityId(relatedEntityId)
                .createdAt(LocalDateTime.now())
                .build();

        activityRepository.save(activity);
    }

    @Override
    @Transactional
    public void recordActivity(Long userId, String activityType, String title, String description, String icon, String status, Long relatedEntityId) {
        if (userId == null) {
            return;
        }
        userRepository.findById(userId).ifPresent(user ->
                recordActivity(user, activityType, title, description, icon, status, relatedEntityId)
        );
    }

    @Override
    @Transactional
    public List<UserActivityDto> getRecentActivities(Long userId) {
        if (userId == null) {
            return List.of();
        }

        List<UserActivity> activities = activityRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);

        // If no explicit activities logged yet, synthesize from existing historical user records
        if (activities.isEmpty()) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                bootstrapHistoricalActivities(user);
                activities = activityRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
            }
        }

        LocalDateTime now = LocalDateTime.now();
        List<UserActivityDto> dtos = new ArrayList<>();

        for (UserActivity act : activities) {
            dtos.add(mapToDto(act, now));
        }

        return dtos;
    }

    @Override
    @Transactional
    public List<UserActivityDto> getRecentActivities(String username) {
        if (username == null) {
            return List.of();
        }
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElse(null);

        if (user == null) {
            return List.of();
        }
        return getRecentActivities(user.getId());
    }

    private UserActivityDto mapToDto(UserActivity act, LocalDateTime now) {
        String relativeTime = computeRelativeTime(act.getCreatedAt(), now);
        String formatted = act.getCreatedAt() != null ? act.getCreatedAt().format(TIME_FORMATTER) : "Recently";

        String badgeClass = "badge-tag";
        if ("ACCEPTED".equalsIgnoreCase(act.getStatus()) || "PASSED".equalsIgnoreCase(act.getStatus())) {
            badgeClass = "badge-easy";
        } else if ("COMPLETED".equalsIgnoreCase(act.getStatus()) || "GENERATED".equalsIgnoreCase(act.getStatus())) {
            badgeClass = "badge-medium";
        } else if ("SAVED".equalsIgnoreCase(act.getStatus()) || "UPDATED".equalsIgnoreCase(act.getStatus())) {
            badgeClass = "badge-company";
        }

        return UserActivityDto.builder()
                .id(act.getId())
                .activityType(act.getActivityType())
                .title(act.getTitle())
                .description(act.getDescription())
                .icon(act.getIcon())
                .status(act.getStatus())
                .statusBadgeClass(badgeClass)
                .relatedEntityId(act.getRelatedEntityId())
                .createdAt(act.getCreatedAt())
                .formattedTime(formatted)
                .relativeTime(relativeTime)
                .build();
    }

    private String computeRelativeTime(LocalDateTime then, LocalDateTime now) {
        if (then == null) {
            return "Just now";
        }
        Duration diff = Duration.between(then, now);
        long seconds = Math.abs(diff.getSeconds());

        if (seconds < 60) {
            return "Just now";
        }
        long minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + " min" + (minutes == 1 ? "" : "s") + " ago";
        }
        long hours = minutes / 60;
        if (hours < 24) {
            return hours + " hr" + (hours == 1 ? "" : "s") + " ago";
        }
        long days = hours / 24;
        if (days == 1) {
            return "Yesterday";
        }
        if (days < 7) {
            return days + " days ago";
        }
        return then.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }

    private void bootstrapHistoricalActivities(User user) {
        // 1. Check recent submissions
        List<Submission> subs = submissionRepository.findTop10ByUserIdOrderBySubmittedAtDesc(user.getId());
        for (Submission s : subs) {
            String pTitle = s.getProblem() != null ? s.getProblem().getTitle() : "DSA Problem";
            String title = ("ACCEPTED".equalsIgnoreCase(s.getStatus()) ? "Solved " : "Attempted ") + pTitle;
            String desc = (s.getLanguage() != null ? s.getLanguage() : "Code") + " • " + (s.getStatus() != null ? s.getStatus() : "SUBMITTED");
            UserActivity act = UserActivity.builder()
                    .user(user)
                    .activityType("DAILY_CHALLENGE")
                    .title(title)
                    .description(desc)
                    .icon("bi-check2-circle")
                    .status(s.getStatus())
                    .relatedEntityId(s.getId())
                    .createdAt(s.getSubmittedAt() != null ? s.getSubmittedAt() : LocalDateTime.now().minusHours(2))
                    .build();
            activityRepository.save(act);
        }

        // 2. Check academic papers
        List<AcademicPaper> papers = paperRepository.findByCreatedByIdOrderByCreatedAtDesc(user.getId());
        for (AcademicPaper p : papers) {
            UserActivity act = UserActivity.builder()
                    .user(user)
                    .activityType("ACADEMIC_PAPER_GENERATED")
                    .title("Generated Examination Paper: " + p.getTitle())
                    .description(p.getSubject() + " • " + p.getTopic() + " (" + p.getQuestionCount() + " Questions)")
                    .icon("bi-magic")
                    .status("GENERATED")
                    .relatedEntityId(p.getId())
                    .createdAt(p.getCreatedAt() != null ? p.getCreatedAt() : LocalDateTime.now().minusDays(1))
                    .build();
            activityRepository.save(act);
        }
    }
}
