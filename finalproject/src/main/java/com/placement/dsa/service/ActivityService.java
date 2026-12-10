package com.placement.dsa.service;

import com.placement.dsa.dto.UserActivityDto;
import com.placement.dsa.entity.User;

import java.util.List;

public interface ActivityService {

    void recordActivity(User user, String activityType, String title, String description, String icon, String status, Long relatedEntityId);

    void recordActivity(Long userId, String activityType, String title, String description, String icon, String status, Long relatedEntityId);

    List<UserActivityDto> getRecentActivities(Long userId);

    List<UserActivityDto> getRecentActivities(String username);
}
