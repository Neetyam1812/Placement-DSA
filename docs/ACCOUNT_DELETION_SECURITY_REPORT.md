# Account Deletion Security & Academic Record Retention Report

## 1. Executive Summary

This report outlines the security policy, authorization matrix, relational integrity strategy, and academic record retention rules governing student account deletion and deactivation in the **Placement DSA** platform.

---

## 2. Retention Policy: Soft Deactivation vs. Hard Deletion

In educational placement preparation platforms, maintaining the integrity of academic assessments, performance benchmarks, and interview analytics is paramount. The platform implements two distinct administrative management tiers:

### Tier 1: Soft Account Deactivation (Toggle Status &rarr; "Disabled")
- **Action**: In `/admin/users`, administrator clicks **Toggle** on an active student.
- **Database Effect**: Updates `users.enabled = false`.
- **Retention Impact**:
  - **Academic Records**: 100% PRESERVED. Code submissions, daily challenge solutions, aptitude test results, mock interview transcripts, and AI-generated academic papers remain intact in MySQL.
  - **Authentication Impact**: The deactivated student is immediately blocked from logging in (Spring Security triggers `DisabledException` with warning notice).
  - **Reversibility**: The administrator can re-enable the student account at any time with a single click.

### Tier 2: Permanent Cascading Account Deletion ("Delete Account")
- **Action**: In `/admin/users`, administrator clicks **Delete**, reviews the modal confirmation dialog, and confirms permanent deletion.
- **Database Effect**: Complete, transactional removal of the student user entity and all related records across 11 foreign-key dependent repositories.
- **Retention Impact**:
  - **Academic Records**: Systematically purged in foreign-key dependency order to honor privacy regulations (such as GDPR "Right to be Forgotten" and FERPA compliance).
  - **Authentication Impact**: The account is permanently deleted. Credentials no longer exist in MySQL, and any active tokens or sessions are invalidated.
  - **Reversibility**: Permanent and irreversible.

---

## 3. The 11-Entity Relational Cascade Deletion Order

To guarantee that hard deletion never triggers MySQL foreign key constraint violations (`Error Code: 1451`) or leaves orphaned records, `UserServiceImpl.deleteStudentAccount()` executes the following topological deletion sequence:

```
Step 1: VerificationTokenRepository.deleteAllByEmail(email)
Step 2: PortfolioRepository.findByUserId(id) -> delete
Step 3: StudentProgressRepository.findByUserId(id) -> delete
Step 4: UserActivityRepository.deleteByUserId(id)
Step 5: SubmissionRepository.deleteAll(findByUserId(id))
Step 6: AptitudeResultRepository.deleteAll(findByUserId(id))
Step 7: MockInterviewRepository.deleteAll(findByUserId(id))
Step 8: PaperGenerationRequestRepository.deleteAll(findByUserId(id))
Step 9: AcademicPaperRepository.deleteAll(findByCreatedById(id))
Step 10: UserBadgeRepository.deleteAll(findByUserId(id))
Step 11: UserQuestionHistoryRepository.deleteByUserId(id)
Step 12: Clear Role Join Table (targetUser.getRoles().clear())
Step 13: UserRepository.delete(targetUser)
```

---

## 4. Multi-Layer Security Safeguards

| Guard ID | Security Enforcement Rule | Implementation Layer | Exception / Response |
| :--- | :--- | :--- | :--- |
| **G-1** | Endpoint access restricted to administrators | Spring Security Filter Chain (`hasRole('ADMIN')`) | HTTP 403 Forbidden for students; HTTP 302 for anonymous |
| **G-2** | Administrator cannot delete their own account | `UserServiceImpl.deleteStudentAccount()` | `IllegalStateException("Security Rule: You cannot delete your own administrator account.")` |
| **G-3** | Administrator cannot delete another administrator account | `UserServiceImpl.deleteStudentAccount()` | `IllegalStateException("Security Rule: Administrator accounts cannot be deleted.")` |
| **G-4** | Platform must always retain at least one active administrator | `UserServiceImpl.deleteStudentAccount()` | `IllegalStateException("Security Rule: The last active administrator account cannot be deleted.")` |
| **G-5** | State changes require authenticated POST | `AdminController.java` (`@PostMapping`) | HTTP 405 Method Not Allowed for GET |
| **G-6** | Role tampering prevented on registration | `UserServiceImpl.registerUser()` | Hardcoded `ROLE_STUDENT` assignment |

---

## 5. UI Safeguards: Single Global Modal Architecture

The confirmation dialog was architected to eliminate Bootstrap 5 stacking-context bugs:
- Positioned outside table and card containers to prevent backdrop trapping.
- Dynamically displays the student's User ID, Name, Email, and Username.
- Displays an irreversible action warning before submission.
- Cancel selection dismisses the dialog cleanly without sending network requests.
