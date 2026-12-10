# Placement DSA — Safe Database, Account Lifecycle, Authentication UI & Functional Report

## Verification Status Summary

| Area | Status | Details |
|---|---|---|
| Explicit Local H2 Persistent File Database | **PASS** | Configured `src/main/resources/application.properties` explicitly for existing persistent H2 file `./data/placement_dsa_db.mv.db` (`jdbc:h2:file:./data/placement_dsa_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE;MODE=MySQL`, `driver-class-name=org.h2.Driver`, `spring.jpa.database=h2`, `spring.jpa.hibernate.ddl-auto=update`). Removed MySQL-to-H2 fallback switching and `Throwable` swallowing from `DataSourceConfig.java`. Confirmed startup log prints `Active Database: H2 2.3.232 (2024-08-11) | URL: jdbc:h2:file:./data/placement_dsa_db`. |
| Independent Production MySQL Profiles | **PASS (Fail-Fast Verified)** | Preserved standalone `src/main/resources/application-mysql.properties` (`mysql`) and `src/main/resources/application-prod.properties` (`prod`) using `com.mysql.cj.jdbc.Driver`, `spring.jpa.database=mysql`, `ddl-auto=update`, and `spring.h2.console.enabled=false`. Launching with `--spring.profiles.active=mysql` while MySQL `3306` is offline fails immediately with `JDBCConnectionException` (no silent fallback to H2). |
| Existing Database Preservation & Restart Persistence | **PASS** | Automated tests run against `jdbc:h2:mem:testdb` (`src/test/resources/application.properties`), keeping `./data/placement_dsa_db.mv.db` SHA-256 unchanged (`5D56F6B8DEEB26AF4480FEBF0AA42BBF8970A5D00E5D87F9C27F7D2562699B6D`) across `.\mvnw.cmd clean test` and `.\mvnw.cmd clean package`. Verified both packaged JAR and `.\mvnw.cmd spring-boot:run` restarts preserve all existing records: `USERS=5` (`admin`, `student`, `aryan`, `manthan123`, `parth123`), `ACADEMIC_PAPERS=2`, `SUBMISSIONS=1`, `APTITUDE_RESULTS=6`, `MOCK_INTERVIEWS=1`, `VERIFICATION_TOKENS=8`, and `DAILY_PROBLEMS=23`. |
| Account Management, Deactivation, Deletion & OTP Isolation | **PASS** | Admin views/filters students on `/admin/users`; disabling a verified student (`toggleUserStatus`) blocks login with `/login?disabled=true` banner while preserving all historical submissions and aptitude results; admin accounts cannot be disabled or deleted; deleting a student (`deleteStudentAccount`) blocks login, purges email OTPs case-insensitively (`deleteAllByEmailIgnoreCase`), preserves published/admin `AcademicPaper` records (`createdBy = null`) and peer users' records, and allows the same email and username to register again cleanly with fresh OTP verification. |
| Authentication Contrast System, Background & 5-Field Registration | **PASS** | Fixed global `.card` CSS specificity override in `src/main/resources/static/css/style.css`; installed `src/main/resources/static/img/auth-workspace-bg.jpg`; verified high-contrast auth forms, clean empty Login (`Username or Email Address`, `Password`), and exact 5-field Registration (`Full Name`, `Username`, `Email Address`, `Password`, `Confirm Password`). |
| Live Gmail SMTP STARTTLS Handshake | **PASS** | Verified direct SMTP AUTH + STARTTLS connection (`SMTP_AUTH_HANDSHAKE=PASS HOST=smtp.gmail.com:587 CONNECTED=true`) using configured host credentials and `jakarta.mail-2.0.3.jar`, plus live `EmailServiceImpl` dispatch on cloned test run. |
| Compiler Deprecation & Warning Check | **PASS** | `Compiling 142 source files` + `Compiling 16 source files`: `0` compiler warnings, `0` errors (`MVN_FINAL_WARNINGS=0`). |
| Maven Automated Test Suite & JAR Package | **PASS** | Ran `.\mvnw.cmd clean test` and `.\mvnw.cmd clean package`: `Tests run: 122, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (`PKG_EXIT=0`). |
| Eclipse IDE Project Configuration | **PASS (Config Verified) / NOT TESTED (GUI)** | Added `WORKING_DIRECTORY=${workspace_loc:dsa}` to `DsaApplication.launch` alongside `.project`, `.classpath`, `.settings/` so Eclipse Run and `.\mvnw.cmd spring-boot:run` resolve `./data/placement_dsa_db.mv.db` identically. Interactive Eclipse IDE GUI startup was not executed because Eclipse IDE binary is not installed on this headless environment. |
| Coding Playground, Aptitude Contrast, Admin Content Visibility & Placement Analytics | **PASS** | Verified via unit/MockMvc suites (`PlatformFunctionalFixesTest`, `AllPagesTest`) and live HTTP (`PROGRESS_STATUS=200`, `PAPERS_STATUS=200`). |
| Interactive Chrome DevTools Visual Rendering | **BLOCKED** | Chrome DevTools failed to attach (`ENOENT` on `DevToolsActivePort`; remote debugging not enabled on host Chrome). |
| Live MySQL 8 Server Connection | **NOT TESTED** | Local MySQL 8 server on `localhost:3306` was not running during verification (confirmed intentional fail-fast behavior on `mysql` profile). |

## Database Backup Guide

See [DATABASE_CONFIGURATION_AND_BACKUP.md](DATABASE_CONFIGURATION_AND_BACKUP.md) for complete Windows PowerShell and Eclipse shutdown, backup (`data/` copy + SHA-256 check), and restore procedures.

## Key Modified & Added Files

- Database & Configuration:
  - `src/main/resources/application.properties` (explicit H2 persistent file `./data/placement_dsa_db`, `H2Dialect` auto-selection via `spring.jpa.database=h2`, `ddl-auto=update`)
  - `src/main/resources/application-mysql.properties` and `src/main/resources/application-prod.properties` (independent MySQL 8 profiles)
  - `src/main/java/com/placement/dsa/config/DataSourceConfig.java` (removed automatic MySQL-to-H2 fallback & exception suppression; logs active database metadata at startup)
  - `DsaApplication.launch` (explicit `WORKING_DIRECTORY=${workspace_loc:dsa}` for Eclipse/Maven DB path parity)
  - `.env.example`, `README.md`, `docs/DATABASE_CONFIGURATION_AND_BACKUP.md`, `docs/PROJECT_REDESIGN_AND_FUNCTIONAL_FIX_REPORT.md`
- Account Management, Security & Auth:
  - `src/main/java/com/placement/dsa/repository/VerificationTokenRepository.java` (`deleteAllByEmailIgnoreCase`)
  - `src/main/java/com/placement/dsa/repository/UserRepository.java`, `src/main/java/com/placement/dsa/dto/UserRegistrationDto.java`, `src/main/java/com/placement/dsa/security/CustomUserDetailsService.java`
  - `src/main/java/com/placement/dsa/service/impl/UserServiceImpl.java` (case-insensitive email/username lookups across OTP & reset flows, protected admin disable guard in `toggleUserStatus`, case-insensitive OTP cleanup and published `AcademicPaper` preservation on `deleteStudentAccount`)
  - `src/main/java/com/placement/dsa/service/impl/EmailServiceImpl.java` (`readEnv`/`readFromDotEnv` unit-test hooks)
  - `src/main/java/com/placement/dsa/controller/AdminController.java`, `src/main/java/com/placement/dsa/security/SecurityConfig.java`, `src/main/resources/templates/auth/login.html`, `src/main/resources/templates/admin/users.html`
- Tests & Auth Assets:
  - `src/test/java/com/placement/dsa/AuthenticationSecurityTest.java` (tests #1–#28)
  - `src/test/java/com/placement/dsa/EmailServiceImplUnitTest.java`
  - `src/main/resources/static/css/style.css`, `src/main/resources/static/img/auth-workspace-bg.jpg`, `src/main/resources/templates/auth/*.html`
