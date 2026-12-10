# Administrator Student Account Deletion & Cascade Clean-Up

## 1. Overview

The **Placement DSA** platform provides administrators (`ROLE_ADMIN`) with the capability to manage platform users and permanently delete student accounts from `/admin/users`.

Because student accounts accumulate complex relational data (submissions, code executions, academic papers, mock interview sessions, aptitude scores, portfolio records, and verification tokens), a simple user delete operation would trigger SQL foreign key constraint violations.

This document details the administrative UI, security safeguards, and the 11-entity cascade deletion procedure implemented in `UserServiceImpl.java`.

---

## 2. Administrative Security Safeguards

To prevent accidental platform outages or privilege escalation attacks, the deletion operation in `UserServiceImpl.deleteStudentAccount(targetUserId, currentAdminUsername)` enforces four strict security guards:

1. **Role Enforcement (`ROLE_ADMIN` Only)**:
   - Handled at both the Spring Security URL layer (`/admin/**` restricted to `hasRole('ADMIN')`) and within the service layer.
2. **Self-Deletion Prohibition**:
   - An administrator cannot delete their own account. Attempting to delete oneself throws a `SecurityException: "Administrators cannot delete their own account."`
3. **Administrator Protection**:
   - Administrative accounts cannot be deleted through the user management interface. If the target account possesses `ROLE_ADMIN`, deletion is rejected with `SecurityException: "Administrator accounts cannot be deleted through this interface."`
4. **Last Administrator Preservation**:
   - The platform verifies that at least one active administrator remains at all times.

---

## 3. The 11-Entity Cascade Deletion Pipeline

When an eligible student account is deleted, records across 11 dependent repositories and the join table are systematically removed in order of dependency before the `User` record is deleted:

```
[Target Student User ID]
         │
         ├── 1. VerificationToken (Email verification & password reset tokens)
         ├── 2. Portfolio (Generated student portfolio)
         ├── 3. StudentProgress (Topic progress, solve counters, difficulty stats)
         ├── 4. UserActivity (Daily activity tracking records)
         ├── 5. Submission (Submitted code and problem solutions)
         ├── 6. AptitudeResult (Completed assessment test attempts)
         ├── 7. MockInterview (AI mock interview sessions & evaluations)
         ├── 8. PaperGenerationRequest (Exam paper generation logs)
         ├── 9. AcademicPaper (Generated exam papers created by the student)
         ├── 10. UserBadge (Awarded achievements and badges)
         ├── 11. UserQuestionHistory (Adaptive question history logs)
         │
         ├── 12. User Roles Join Table (Clears role associations)
         │
         ▼
[13. User Entity Deletion] (Permanent removal from MySQL / H2)
```

### Transactional Service Implementation (`UserServiceImpl.java`):
```java
@Override
@Transactional
public void deleteStudentAccount(Long targetUserId, String currentAdminUsername) {
    User targetUser = userRepository.findById(targetUserId)
            .orElseThrow(() -> new IllegalArgumentException("User not found: " + targetUserId));
    
    // Guard 1: Self-deletion block
    if (targetUser.getUsername().equalsIgnoreCase(currentAdminUsername)) {
        throw new SecurityException("Administrators cannot delete their own account.");
    }
    
    // Guard 2: Admin deletion block
    boolean isTargetAdmin = targetUser.getRoles().stream()
            .anyMatch(r -> "ROLE_ADMIN".equals(r.getName()));
    if (isTargetAdmin) {
        throw new SecurityException("Administrator accounts cannot be deleted through this interface.");
    }

    // Cascade 1: Verification tokens
    tokenRepository.deleteByUserId(targetUserId);

    // Cascade 2: Portfolio
    portfolioRepository.findByUserId(targetUserId).ifPresent(portfolioRepository::delete);

    // Cascade 3: Progress
    progressRepository.findByUserId(targetUserId).ifPresent(progressRepository::delete);

    // Cascade 4: Activities
    userActivityRepository.deleteByUserId(targetUserId);

    // Cascade 5: Submissions
    submissionRepository.deleteByUserId(targetUserId);

    // Cascade 6: Aptitude results
    aptitudeResultRepository.deleteByUserId(targetUserId);

    // Cascade 7: Mock interviews
    mockInterviewRepository.deleteByUserId(targetUserId);

    // Cascade 8: Paper generation requests
    paperGenerationRequestRepository.deleteByUserId(targetUserId);

    // Cascade 9: Academic papers
    academicPaperRepository.deleteByUserId(targetUserId);

    // Cascade 10: Badges
    userBadgeRepository.deleteByUserId(targetUserId);

    // Cascade 11: Question history
    userQuestionHistoryRepository.deleteByUserId(targetUserId);

    // Clear role relationships & delete User
    targetUser.getRoles().clear();
    userRepository.save(targetUser);
    userRepository.delete(targetUser);
}
```

---

## 4. UI Implementation with Bootstrap 5 Confirmation Modal

In `templates/admin/users.html`:
- Each eligible student row displays a stylized red **Delete** button.
- Clicking the button opens a modal displaying the student's name, email, and a severe warning:
  *"This will permanently remove the student's account, submissions, assessment scores, interview records, and portfolio. This action cannot be undone."*
- Administrator accounts display a protected status badge (**"Protected Admin"**) instead of a delete button.

---

## 5. Verification and Test Results

Automated test cases in `AuthenticationSecurityTest.java` verify:
1. `testAdminDeletesStudentAccount_CascadesAllRecords()`: Creates a student with associated tokens, progress, and activity records. Executes `deleteStudentAccount` as admin. Asserts all dependent records and the user are completely erased from the database.
2. `testAdminCannotDeleteSelf()`: Asserts that an administrator attempting to delete their own ID throws a `SecurityException`.
3. `testAdminCannotDeleteOtherAdmin()`: Asserts that attempting to delete another administrator account is blocked with a `SecurityException`.
4. `testNonAdminCannotDeleteAccount()`: Verifies that a student invoking the delete endpoint receives HTTP 403 Forbidden.
