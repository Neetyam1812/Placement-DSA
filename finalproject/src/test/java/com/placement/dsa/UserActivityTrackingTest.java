package com.placement.dsa;

import com.placement.dsa.dto.UserActivityDto;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.UserActivityRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.ActivityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class UserActivityTrackingTest {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserActivityRepository activityRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = userRepository.findByUsername("student").orElseGet(() -> {
            User u = new User();
            u.setUsername("activity_test_user");
            u.setEmail("activity_test@example.com");
            u.setPassword("password123");
            u.setFullName("Activity Test User");
            return userRepository.save(u);
        });
    }

    @Test
    @DisplayName("Should successfully record code submission activity")
    void testRecordCodeSubmission() {
        activityService.recordActivity(
                testUser,
                "CODE_SUBMISSION",
                "Solved Two Sum",
                "Java • Easy • 15ms execution time",
                "bi-check-circle-fill",
                "ACCEPTED",
                101L
        );

        List<UserActivityDto> activities = activityService.getRecentActivities(testUser.getId());
        assertThat(activities).isNotEmpty();

        UserActivityDto latest = activities.get(0);
        assertThat(latest.getTitle()).isEqualTo("Solved Two Sum");
        assertThat(latest.getDescription()).contains("Java • Easy");
        assertThat(latest.getRelativeTime()).isIn("Just now", "1 min ago", "0 mins ago");
    }

    @Test
    @DisplayName("Should successfully record aptitude and mock interview activities")
    void testRecordAptitudeAndMockInterview() {
        activityService.recordActivity(
                testUser,
                "APTITUDE_TEST",
                "Aptitude Test: Quantitative Aptitude",
                "Scored 85.0% (17/20 correct) - Level: Advanced",
                "bi-cpu",
                "COMPLETED",
                202L
        );

        activityService.recordActivity(
                testUser,
                "MOCK_INTERVIEW",
                "Mock Interview: SDE Technical Round",
                "Topic: Dynamic Programming - Final Score: 82/100",
                "bi-camera-video",
                "COMPLETED",
                303L
        );

        List<UserActivityDto> activities = activityService.getRecentActivities(testUser.getId());
        assertThat(activities.size()).isGreaterThanOrEqualTo(2);

        boolean hasAptitude = activities.stream().anyMatch(a -> a.getTitle().contains("Aptitude Test"));
        boolean hasInterview = activities.stream().anyMatch(a -> a.getTitle().contains("Mock Interview"));

        assertThat(hasAptitude).isTrue();
        assertThat(hasInterview).isTrue();
    }
}
