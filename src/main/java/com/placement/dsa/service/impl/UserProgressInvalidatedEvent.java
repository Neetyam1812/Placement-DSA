package com.placement.dsa.service.impl;

/**
 * Internal application event emitted after a user completes or mutates a tracked activity,
 * allowing per-user dashboard/analytics/activity caches to evict immediately.
 */
public record UserProgressInvalidatedEvent(Long userId) {
}
