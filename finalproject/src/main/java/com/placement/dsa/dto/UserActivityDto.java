package com.placement.dsa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityDto {
    private Long id;
    private String activityType;
    private String title;
    private String description;
    private String icon;
    private String status;
    private String statusBadgeClass;
    private Long relatedEntityId;
    private LocalDateTime createdAt;
    private String formattedTime;
    private String relativeTime;
}
