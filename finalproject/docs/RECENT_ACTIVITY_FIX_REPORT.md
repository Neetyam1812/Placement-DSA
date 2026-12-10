# Real-Time User Activity Tracking & Backend Fix Report

**Application:** Placement DSA Platform  
**Target Feature:** Student Dashboard Recent Activity Feed  
**Date:** November 2026  
**Status:** COMPLETE & VERIFIED  

---

## 1. Problem Statement

Previously, the "Recent Activity" card on the student dashboard failed to reflect actual user events:
- There was no dedicated activity tracking entity in the database.
- The dashboard relied on `portfolio.recentSubmissions` from `PortfolioServiceImpl`, which contained fallback dummy submissions from August 2026.
- Solving problems, taking aptitude tests, completing mock interviews, and generating academic papers left no recorded audit trail on the dashboard.

---

## 2. Architectural Solution

### A. Entity: `UserActivity.java`
Created a persistent JPA entity mapped to table `user_activities` with composite indexing for performant retrieval:
- `id` (Long, Primary Key)
- `user` (ManyToOne mapping to User)
- `activityType` (String: `CODE_SUBMISSION`, `APTITUDE_TEST`, `MOCK_INTERVIEW`, `ACADEMIC_PAPER`, `PROFILE_UPDATE`)
- `title` (String, max 200)
- `description` (String, max 500)
- `icon` (String Bootstrap icon class, e.g. `bi-check-circle-fill`, `bi-cpu`, `bi-camera-video`, `bi-journal-check`)
- `status` (String: `ACCEPTED`, `COMPLETED`, `GENERATED`, `UPDATED`)
- `relatedEntityId` (Long: ID of problem, exam, session, or paper)
- `createdAt` (LocalDateTime with `@CreationTimestamp`)
- Index: `idx_user_activity_created` on `(user_id, createdAt DESC)`

### B. Repository: `UserActivityRepository.java`
- `findTop10ByUserIdOrderByCreatedAtDesc(Long userId)`
- `findTop10ByUserUsernameOrderByCreatedAtDesc(String username)`

### C. Service Layer: `ActivityService` & `ActivityServiceImpl`
- Provides `recordActivity(...)` for asynchronous, non-blocking activity creation.
- Provides `getRecentActivities(Long userId)` and `getRecentActivities(String username)`.
- Implements human-friendly relative time calculations:
  - "Just now" (under 1 minute)
  - "X mins ago"
  - "X hours ago"
  - "Yesterday"
  - "X days ago"
- **Historical Bootstrapping:** If `user_activities` is empty for a student with historical submissions or generated papers, `ActivityServiceImpl` automatically bootstraps legitimate initial activities from real historical database records.

---

## 3. Event Wiring Across Application Services

The activity recording logic is integrated directly into core workflows:
1. **Code Submissions (`SubmissionServiceImpl.java`):** Records accepted/attempted problem submissions with language, runtime, and difficulty.
2. **Aptitude Tests (`AptitudeServiceImpl.java`):** Records completed aptitude tests with category, score percentage, and accuracy.
3. **Mock Interviews (`MockInterviewServiceImpl.java`):** Records completed interview sessions with topic and final score.
4. **Academic Papers (`AcademicPaperServiceImpl.java`):** Records generated examination papers with question count and subject.
5. **Profile Updates (`UserServiceImpl.java`):** Records student profile updates.

---

## 4. Frontend Integration (`dashboard.html`)

- The dashboard template loops dynamically over `recentActivities`.
- Displays activity-specific icons, titles, metadata, and relative timestamps ("5 mins ago", "Just now").
- Graceful empty state renders if no activities have occurred yet, with a direct CTA to start the Daily Challenge.
- All dummy August 2026 data was removed.
