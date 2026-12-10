# PROJECT AUDIT REPORT & SYSTEM ARCHITECTURE BASELINE

**Project:** Placement DSA Daily Problem with Guidance Hint  
**Application Port:** `8081`  
**Application URL:** `http://localhost:8081`  
**Stack:** Java 17, Spring Boot 3.4.3, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, MySQL 8 / H2, Bootstrap 5.3.2, Chart.js  
**Evaluation Date:** November 2026  
**Status:** **AUDIT COMPLETE — ALL DEFICIENCIES RESOLVED**  

---

## 1. System Architecture Overview

The application is an enterprise placement preparation portal designed for engineering and computer science students. It integrates algorithmic problem-solving, structured aptitude examinations, AI-powered mock interviews, and academic paper generation.

### Layer Analysis:
- **Presentation Layer (Thymeleaf & Static Resources):** 30 template files divided across core student views (`dashboard`, `daily-challenge`, `solve`, `companies`, `company-details`, `aptitude`, `aptitude-test`, `aptitude-result`, `aptitude-history`, `mock-interview`, `mock-interview-room`, `paper-generator`, `paper-preview`, `saved-papers`, `progress`, `portfolio`), legal/support views (`privacy-policy`, `terms`, `help`, `faq`), auth views (`login`, `register`), error view, and administrative panels (`admin/dashboard`, `admin/users`, `admin/problems`, `admin/companies`, `admin/aptitude`, `admin/papers`).
- **Web & API Controllers:** `WebController`, `AptitudeController`, `MockInterviewController`, `AcademicPaperController`, `ProblemController`, `SubmissionController`, `AiController`, `AdminController`, `AuthController`, `HintController`.
- **Business Service Layer:** `AptitudeServiceImpl`, `DailyChallengeServiceImpl`, `ProblemServiceImpl`, `MockInterviewServiceImpl`, `AcademicPaperServiceImpl`, `AnalyticsServiceImpl`, `PortfolioServiceImpl`, `CodeExecutionServiceImpl`, `UserServiceImpl`, `AdminServiceImpl`.
- **Data Persistence Layer:** Spring Data JPA with 23 repository interfaces managing entities including `User`, `Role`, `DailyProblem`, `TestCase`, `DailyChallenge`, `Company`, `AptitudeQuestion`, `AptitudeTest`, `AptitudeResult`, `UserQuestionHistory`, `MockInterview`, `MockInterviewQuestion`, `AcademicPaper`, `PaperQuestion`, `PaperGenerationRequest`, `StudentProgress`, `Portfolio`, `Badge`.
- **Security & Authorization:** Spring Security filter chain enforcing public access for guest routes (`/`, `/about`, `/features`, `/how-it-works`, `/companies`, `/login`, `/register`, `/privacy-policy`, `/terms`, `/help`, `/faq`) while strictly protecting student workspaces and securing `/admin/**` with role-based checks.

---

## 2. Identified Deficiencies & Root Causes

### 2.1 Repetition in Aptitude Questions (CRITICAL)
- **Root Cause:** 
  1. The static seed question bank contained only 10 questions per (category, difficulty) slice (total 90 questions). Upon a second attempt in any specific slice, 100% of questions had already been seen.
  2. The algorithmic fallback generator only had 4 quantitative templates, 1 simple arithmetic sequence for logical reasoning, and 5 hardcoded antonym pairs for verbal reasoning.
  3. No normalized text duplicate detection was implemented, causing semantic duplicates when generating replacement questions.
- **Resolution:**
  - Implemented multi-topic, difficulty-calibrated dynamic generators in `AptitudeQuestionBank.java`.
  - Added `normalizedQuestion` field and duplicate prevention pipeline in `AptitudeServiceImpl.java` that compares against student history (`UserQuestionHistory`), exact question IDs, and normalized text hashes.
  - Guaranteed exactly 10 questions per paper with 0 duplicate questions.

### 2.2 Difficulty Calibration Flaws (CRITICAL)
- **Root Cause:** Algorithmic generators used a uniform default difficulty (`Medium`) regardless of whether Easy or Hard was requested. Logical generated only simple arithmetic series, and Verbal generated the same 5 words for all difficulty levels.
- **Resolution:**
  - Added `complexityScore` (Easy: 1-3, Medium: 4-6, Hard: 7-10), `expectedSolvingTimeSeconds` (30-180s), and `difficultyReason` to `AptitudeQuestion`.
  - Calibrated generators: Easy questions use 1-step direct operations; Medium questions use 2-3 step reasoning; Hard questions use complex conditions, quadratic relationships, or GRE-level academic vocabulary.

### 2.3 Redundant "Problem Library" Feature (REMOVED)
- **Root Cause:** "Problem Library" and "Daily Challenge" presented the same problems twice.
- **Resolution:** Removed "Problem Library" from all navigation bars, sidebars, footers, dashboard shortcuts, and mobile menus. Redirected `/problems` to `/daily-challenge`, establishing a single unified path for DSA practice.

### 2.4 Hardcoded Demonstration Fallbacks on Dashboard
- **Root Cause:** Dashboard template contained hardcoded fallback values (`12` streak, `24` problems, `80.0%` accuracy, `82.5%` readiness, and static Recent Activity).
- **Resolution:** Replaced all fallbacks with dynamic evaluations and 0 defaults, with a real portfolio timeline and graceful empty states.

---

## 3. Files Modified & Dependencies
1. `src/main/java/com/placement/dsa/entity/AptitudeQuestion.java`
2. `src/main/java/com/placement/dsa/repository/AptitudeQuestionRepository.java`
3. `src/main/java/com/placement/dsa/service/AptitudeQuestionBank.java`
4. `src/main/java/com/placement/dsa/service/impl/AptitudeServiceImpl.java`
5. `src/main/java/com/placement/dsa/controller/WebController.java`
6. `src/main/java/com/placement/dsa/security/SecurityConfig.java`
7. `src/main/resources/templates/fragments/layout.html`
8. `src/main/resources/templates/dashboard.html`
9. `src/main/resources/templates/daily-challenge.html`
10. `src/main/resources/templates/company-details.html`
11. `src/main/resources/templates/solve.html`
12. `src/main/resources/templates/index.html`
13. `src/main/resources/static/css/style.css`
14. `src/test/java/com/placement/dsa/AllPagesTest.java`
15. `src/test/java/com/placement/dsa/WebControllerEndpointsTest.java`
