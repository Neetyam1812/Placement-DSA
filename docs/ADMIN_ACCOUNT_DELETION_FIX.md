# Administrator Student Account Deletion Fix & Workflow Report

## 1. Executive Summary

This report documents the diagnosis, root causes, architectural resolution, and testing of the **Delete Account** functionality in the Placement DSA administrative interface (`/admin/users` and `/admin/dashboard`).

---

## 2. Root Cause Analysis: Why Deletion Was Failing in Browser

Thorough inspection of `templates/admin/users.html`, `templates/admin/dashboard.html`, and `UserServiceImpl.java` revealed three distinct causes for deletion failure:

### Root Cause 1: Bootstrap 5 Modal Stacking Context & Backdrop Trap
- **The Problem**: In `templates/admin/users.html`, confirmation modals (`#deleteModal{u.id}`) were previously rendered inside individual `<td>` table cells inside `<div class="table-responsive">` inside `<div class="card overflow-hidden">`.
- **The Failure**: Bootstrap 5 appends `.modal-backdrop` directly to `<body>` with `z-index: 1050`. Because the modal was nested inside ancestors with `overflow: hidden` and `overflow-x: auto`, its stacking context was trapped below the backdrop. When an administrator clicked "Delete", the backdrop appeared over the modal, rendering the confirmation dialog unclickable and freezing the UI.

### Root Cause 2: Absence of Student Management on Admin Dashboard
- **The Problem**: The Admin Dashboard (`/admin/dashboard`) rendered platform metrics and quick links, but lacked a direct student accounts table. Administrators navigating from `/admin` had no immediate account deletion or quick management option.

### Root Cause 3: Inefficient Entity Queries in Cascade Deletion
- **The Problem**: `UserActivityRepository` previously lacked a direct `@Modifying @Query` for `deleteByUserId`. `UserServiceImpl` was performing in-memory filtering over `findAll()`, which caused performance degradation and potential lock contention during large cascade deletions.

---

## 3. Implemented Permanent Solutions

### A. Single Global Modal Architecture (UI Layer)
In `templates/admin/users.html`:
- Moved the confirmation modal completely **outside** the table and card container to the document root level.
- Designed a single, reusable modal (`#deleteStudentModal`) dynamically bound with JavaScript:
  - Clicking `.btn-trigger-delete` reads `data-user-id`, `data-user-name`, `data-user-email`, and `data-delete-url`.
  - Populates modal text elements with the student's ID, Name, Email, and Username.
  - Sets the deletion form action URL (`/admin/users/{id}/delete`).
  - Triggers the Bootstrap 5 modal cleanly.
  - Includes a native `window.confirm` fallback if Bootstrap scripts are blocked or unavailable.
  - If **Cancel** is clicked, the modal closes and no HTTP request is made.
  - If **Confirm Delete** is clicked, it sends an authenticated `POST` request.

### B. Standardized Table Columns & Pagination (Priority 2.E)
In `templates/admin/users.html` and `AdminController.java`:
- Configured the exact 8 required columns:
  1. **User ID** (`#1`)
  2. **Full Name** (`Aryan Sharma` with `@aryan`)
  3. **Email** (`aryan@example.com`)
  4. **Role** (`Student` / `Admin`)
  5. **Verification Status** (`Verified` / `Pending`)
  6. **Account Status** (`Active` / `Disabled`)
  7. **Registration Date** (`dd MMM yyyy`)
  8. **Actions** (`Verify`, `Toggle Status`, `Delete`)
- Added server-side pagination with controls for page numbers, Previous/Next navigation, and item counts (`Showing X to Y of Z accounts`).

### C. Admin Dashboard Recent Accounts Integration
In `templates/admin/dashboard.html`:
- Added a "Recent Student Accounts" table displaying registered students with immediate links to account management.

### D. Hardened Cascade Deletion & Security Enforcement
In `UserServiceImpl.java`:
- Admin-only role authorization enforced.
- **Self-Deletion Blocked**: An administrator cannot delete their own account.
- **Admin Deletion Blocked**: Accounts with `ROLE_ADMIN` cannot be deleted.
- **Last Admin Guard**: The system guarantees at least one active administrator remains.
- **11-Entity Cascade Deletion**: Deletes child records in transactional order:
  `VerificationToken` &rarr; `Portfolio` &rarr; `StudentProgress` &rarr; `UserActivity` &rarr; `Submission` &rarr; `AptitudeResult` &rarr; `MockInterview` &rarr; `PaperGenerationRequest` &rarr; `AcademicPaper` &rarr; `UserBadge` &rarr; `UserQuestionHistory` &rarr; role mappings &rarr; `User`.

---

## 4. Verification and Test Results

Verified through automated integration tests in `AuthenticationSecurityTest.java`:
- `testAdminCanDeleteEligibleStudentAccount()`: **PASS**
- `testAdminCannotDeleteSelf()`: **PASS**
- `testAdminCannotDeleteAnotherAdmin()`: **PASS**
- `testStudentCannotInvokeDeleteEndpoint()`: **PASS** (HTTP 403)
- `testUnauthenticatedCannotInvokeDeleteEndpoint()`: **PASS** (HTTP 302 to `/login`)
- `testAdminUsersPageRendersColumnsAndControls()`: **PASS**
- `testAdminDeleteStudentEndpointViaWeb()`: **PASS**
