# Admin User Management Report

## 1. Overview
The Admin User Management subsystem located at `/admin/users` provides platform administrators with real-time visibility and granular control over student and staff accounts.

## 2. Access Control
Access to `/admin/**` endpoints is strictly enforced by Spring Security:
```java
.requestMatchers("/admin/**").hasRole("ADMIN")
```
Any non-admin or unauthenticated access attempt triggers an immediate HTTP 403 Forbidden or redirection to login.

## 3. User Management Interface & Columns
The updated management table at `/admin/users` displays live database records with the following columns:

| Column | Field | Display Details |
|---|---|---|
| **ID** | `u.id` | Numeric identifier (`#1`, `#2`) |
| **User & Credentials** | `u.fullName`, `u.username`, `u.email` | Formatted user profile with avatar handle |
| **Role** | `u.roles` | Colored badges: `Admin` (Red) / `Student` (Blue) |
| **College & Degree** | `u.college`, `u.degree` | Academic affiliation and graduation details |
| **Email Verification** | `u.emailVerified` | `Verified` (Green check) or `Pending` (Yellow clock) |
| **Account Status** | `u.enabled` | `Active` (Green) or `Disabled` (Secondary) |
| **Registered Date** | `u.createdAt` | Formatted timestamp (e.g., `23 Nov 2026`) |
| **Actions** | Toggle Status, Manual Verify | Interactive admin controls |

## 4. Search & Filtering Capabilities
Administrators can filter users in real time using query parameters:
- **Search Query (`search`)**: Case-insensitive substring match on Full Name, Username, or Email.
- **Verification Status (`verificationStatus`)**: `ALL`, `VERIFIED`, or `PENDING`.
- **Account Status (`accountStatus`)**: `ALL`, `ACTIVE`, or `DISABLED`.
- **Sorting**: Newest registrations appear at the top by default (`id DESC`).

## 5. Administrative Actions
1. **Enable / Disable Account**:
   - POST `/admin/users/{id}/toggle-status`
   - Immediately flips `u.enabled` flag in MySQL.
   - Disabled users are blocked from logging in.
2. **Manual Email Verification**:
   - POST `/admin/users/{id}/verify-email`
   - Enables administrators to verify accounts manually if a student experiences email delivery delays.
