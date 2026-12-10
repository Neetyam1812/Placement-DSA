# QUESTION SOURCE AUDIT REPORT
**Project:** Placement DSA Daily Problem with Guidance Hint  
**Architecture:** Java 21 / 17, Spring Boot 3.4.3, Spring Data JPA, Thymeleaf, Spring Security, H2 (In-Memory) / MySQL 8.0+  
**Audit Date:** October 25, 2026  
**Auditor:** Senior Java Spring Boot Architect & QA Database Auditor  

---

## 1. Executive Summary

A comprehensive, line-by-line static and runtime audit of the **Placement DSA Daily Problem with Guidance Hint** codebase was performed to determine the exact origin, generation pathway, persistence layer, and provenance metadata of every question displayed across the platform.

### Summary of Question Sources Found:
1. **DSA Coding Problems (23 Problems):**
   - **Origin:** Hardcoded seed data initialized programmatically via `DataInitializer.java` on application startup and persisted to the relational database table `daily_problems`.
   - **MNC Past-Year Claim:** The questions represent **community-reported interview patterns** and public-domain algorithmic benchmarks (e.g., LeetCode/GeeksforGeeks-style canonical interview questions). They are **not** proprietary, official MNC test-bank items provided directly by companies.
   - **Provenance Status:** Now categorized with formal enum `SourceType.COMMUNITY_REPORTED` and verified provenance metadata fields (`sourceType`, `sourceName`, `roleName`, `verificationStatus`).
2. **Daily Challenge:**
   - **Origin:** Database-backed via table `daily_challenges`, which holds a foreign-key relationship (`problem_id`) pointing to `daily_problems`.
3. **Aptitude Practice & Tests (30+ Questions across 4 Tests):**
   - **Origin:** Programmatically seeded into table `aptitude_questions` by `DataInitializer.java`.
4. **Academic Examination Papers (MCQs, Short Answers, Coding):**
   - **Origin:** Dynamically generated via a dual-engine architecture:
     - Real-time AI generation via `OpenAIProvider.java` (`gpt-4o-mini`) or `GeminiProvider.java` (`gemini-1.5-flash`) when valid API credentials exist in environment variables.
     - Deterministic fallback via `IntelligentFallbackAIProvider.java` and `DemoProvider.java` when external AI keys are absent.
   - **Persistence:** Persisted in `academic_papers` and `paper_questions` tables.
5. **Progressive Hints (5 Tiers per problem):**
   - **Origin:** Dual-source: Seeded static hints in `hints` table, supplemented dynamically by `AIService.generateProgressiveHint()`.

---

## 2. End-to-End Execution Trace per Feature

### Feature 1: Daily Challenge
- **Page URL:** `/daily-challenge` and `/dashboard`
- **Frontend File:** `src/main/resources/templates/daily-challenge.html` (lines 25–48) & `dashboard.html` (lines 80–120)
- **API Endpoint & HTTP Method:** `GET /daily-challenge` & `GET /dashboard`
- **Controller Class & Method:** `com.placement.dsa.controller.WebController.dailyChallenge(Model, Authentication)`
- **Service Class & Method:** `com.placement.dsa.service.impl.ProblemServiceImpl.getTodayChallenge()`
- **Repository & Entity:** `com.placement.dsa.repository.DailyChallengeRepository` → `com.placement.dsa.entity.DailyChallenge` (joins `DailyProblem`)
- **Database Table & Columns:** `daily_challenges` (`id`, `challenge_date`, `day_number`, `is_active`, `problem_id`) JOIN `daily_problems` (`id`, `title`, `difficulty`, `topic`, `source_type`, `verification_status`)
- **Question Generation Flow:**
  `daily-challenge.html → GET /daily-challenge → WebController.dailyChallenge() → ProblemService.getTodayChallenge() → DailyChallengeRepository.findByChallengeDate(LocalDate.now()) → daily_challenges table → DailyProblem entity → Thymeleaf rendering`
- **Source Classification:** **Database-backed (Seeded via `DataInitializer.java` line 209).**
- **Verification Status:** Verified via MockMvc test `WebControllerEndpointsTest.testDailyChallengePage()` and live H2 database inspection.

---

### Feature 2: Problem Catalogue & Library Filters
- **Page URL:** `/problems`
- **Frontend File:** `src/main/resources/templates/problems.html` (lines 25–105)
- **API Endpoint & HTTP Method:** `GET /problems?search={query}&difficulty={level}&topic={topic}`
- **Controller Class & Method:** `com.placement.dsa.controller.WebController.problems(...)`
- **Service Class & Method:** `com.placement.dsa.service.impl.ProblemServiceImpl.searchProblems(search, difficulty, topic)`
- **Repository & Entity:** `com.placement.dsa.repository.DailyProblemRepository.searchProblems(...)` → `com.placement.dsa.entity.DailyProblem`
- **Database Table & Columns:** `daily_problems` (`id`, `title`, `slug`, `difficulty`, `topic`, `constraints`, `sample_input`, `sample_output`, `expected_time_complexity`, `expected_space_complexity`, `source_type`, `source_name`, `role_name`, `verification_status`)
- **Question Generation Flow:**
  `problems.html (Filter form) → GET /problems?difficulty=Easy → WebController.problems() → ProblemService.searchProblems() → DailyProblemRepository.searchProblems() [Case-insensitive SQL: UPPER(p.difficulty) = UPPER(:difficulty)] → List<DailyProblem> → problems.html`
- **Source Classification:** **Database-backed (Seeded via `DataInitializer.java` lines 170–985).**
- **Verification Status:** Verified via `DifficultyClassificationTest.testEasyFilterExclusivity()`, `testMediumFilterExclusivity()`, and `testHardFilterExclusivity()`.

---

### Feature 3: Problem Solving & Playground
- **Page URL:** `/solve/{id}`
- **Frontend File:** `src/main/resources/templates/solve.html` (lines 10–200)
- **API Endpoint & HTTP Method:** `GET /solve/{id}`
- **Controller Class & Method:** `com.placement.dsa.controller.WebController.solveProblem(@PathVariable Long id, Model, Authentication)`
- **Service Class & Method:** `com.placement.dsa.service.impl.ProblemServiceImpl.getProblemById(Long id)`
- **Repository & Entity:** `com.placement.dsa.repository.DailyProblemRepository.findById(id)`
- **Database Table & Columns:** `daily_problems`, `hints`, `test_cases`, `problem_company_mapping`
- **Question Flow:**
  `solve.html → GET /solve/1 → WebController.solveProblem() → ProblemService.getProblemById(1) → DailyProblemRepository.findById(1) → Model attributes: problem, hints, testCases → solve.html`
- **Source Classification:** **Database-backed with relational hint/test-case mapping.**
- **Verification Status:** Verified via `QuestionSourceAuditTest.testProblemSolvePageLoadsWithProvenance()`.

---

### Feature 4: Progressive Hints (5-Tier Guidance System)
- **Page URL:** `/solve/{id}` (Tab 2: "Progressive Hints")
- **Frontend File:** `src/main/resources/templates/solve.html` (lines 80–120) & `static/js/solve.js`
- **API Endpoint & HTTP Method:** `POST /api/ai/hint` (JSON: `{problemId: 1, hintLevel: 1}`)
- **Controller Class & Method:** `com.placement.dsa.controller.AIController.getHint(@RequestBody Map<String, Object> payload)`
- **Service Class & Method:** `com.placement.dsa.ai.AIServiceImpl.generateProgressiveHint(problem, hintLevel)`
- **AI Provider & Fallback:**
  - Primary AI: `GeminiProvider.java` / `OpenAIProvider.java` using prompt template `PromptTemplates.PROGRESSIVE_HINT_PROMPT`
  - Deterministic Fallback: `DemoProvider.java` (lines 502–525) delivering tiered pedagogical guidance:
    - *Tier 1:* Understand the Goal
    - *Tier 2:* Invariant & Mathematical Complement
    - *Tier 3:* Optimal Data Structure Selection
    - *Tier 4:* Step-by-Step Algorithmic Approach
    - *Tier 5:* Syntax-Neutral Pseudocode
- **Source Classification:** **Hybrid (Pre-seeded DB hints in `hints` table + On-demand Dynamic AI Generator).**
- **Verification Status:** Verified via `AiProviderValidationTest.testProgressiveHintGeneration()`.

---

### Feature 5: Code Execution & Compilation Sandbox
- **Page URL:** `/solve/{id}`
- **Frontend File:** `src/main/resources/templates/solve.html` & `static/js/solve.js`
- **API Endpoints:**
  - `POST /api/code/run` (runs against visible test cases)
  - `POST /api/code/submit` (evaluates against visible + hidden test cases, updates user streak & XP)
- **Controller Class & Method:** `com.placement.dsa.controller.CodeExecutionController.runCode(...)` and `submitCode(...)`
- **Service Class & Method:** `com.placement.dsa.service.impl.CodeExecutionServiceImpl`
- **Sandbox Architecture:**
  - In-process safe sandbox using Java standard libraries, regex AST validation, and memory/time limit enforcement.
  - Multi-language support: Java 17, Python 3, C++17, C99.
- **Source Classification:** **Engine-evaluated against database-stored `test_cases` table.**
- **Verification Status:** Verified via `ProblemExecutionTest` (9 automated tests for syntax errors, timeouts, wrong answers, and correct solutions).

---

### Feature 6: Aptitude Practice & Screening Assessments
- **Page URL:** `/aptitude` and `/aptitude/test/{id}`
- **Frontend File:** `src/main/resources/templates/aptitude.html` & `aptitude-test.html`
- **API Endpoints:** `GET /aptitude`, `GET /aptitude/test/{id}`, `POST /api/aptitude/submit`
- **Controller Class & Method:** `com.placement.dsa.controller.WebController.aptitude()`, `takeAptitudeTest(...)`
- **Service Class & Method:** `com.placement.dsa.service.impl.AptitudeServiceImpl.getTestQuestions(category, count, difficulty)`
- **Repository & Entity:** `com.placement.dsa.repository.AptitudeQuestionRepository` → `com.placement.dsa.entity.AptitudeQuestion`
- **Database Table & Columns:** `aptitude_questions` (`id`, `category`, `sub_topic`, `difficulty`, `question`, `option_a`, `option_b`, `option_c`, `option_d`, `correct_option`, `explanation`)
- **Question Flow:**
  `takeAptitudeTest(id=2) → test.getCategory()="Quantitative", test.getDifficulty()="Medium" → AptitudeService.getTestQuestions("Quantitative", 10, "Medium") → AptitudeQuestionRepository.findByCategoryAndDifficultyIgnoreCase("Quantitative", "Medium") → aptitude-test.html`
- **Source Classification:** **Database-backed (Seeded via `DataInitializer.java` lines 882–1002).**
- **Verification Status:** Verified via `DifficultyClassificationTest.testAptitudeDifficultyFiltering()`.

---

### Feature 7: AI Academic Question Paper Generator
- **Page URL:** `/paper-generator` & `/paper-preview/{id}`
- **Frontend File:** `src/main/resources/templates/paper-generator.html`
- **API Endpoint & HTTP Method:** `POST /api/paper/generate`
- **Controller Class & Method:** `com.placement.dsa.controller.PaperGenerationController.generatePaper(@RequestBody PaperGenerationDto)`
- **Service Class & Method:** `com.placement.dsa.service.impl.PaperServiceImpl.generateAndSavePaper(...)`
- **AI Engine Hierarchy:**
  1. `AIServiceImpl.java` checks `OpenAIProvider.isConfigured()` (checks `openai.api.key`).
  2. If absent, checks `GeminiProvider.isConfigured()` (checks `gemini.api.key`).
  3. If both absent, falls back gracefully to `IntelligentFallbackAIProvider.java` and `DemoProvider.java`.
- **Difficulty Calibration Flow:**
  - Evaluates `request.getDifficulty()` (`Easy`, `Medium`, `Hard`).
  - Calibrates Section A (MCQs), Section B (Short Answers), and Section C (Coding Questions) so that Easy papers receive exclusively fundamental algorithms (e.g., Array reversal, Tree Max Depth, Fibonacci) and never complex DP or Graph cycles.
- **Database Table & Columns:** `academic_papers` and `paper_questions` (`paper_id`, `section_name`, `question_number`, `question_text`, `question_type`, `marks`, `difficulty`, `options_json`, `correct_answer`, `explanation`).
- **Source Classification:** **Dynamic AI Generation with Curated Rule-Based Academic Fallback.**
- **Verification Status:** Verified via `AiProviderValidationTest.testPaperGenerationDifficultyCalibrationEasy()` and `testPaperGenerationDifficultyCalibrationHard()`.

---

### Feature 8: Mock Interview Evaluation Engine
- **Page URL:** `/mock-interview`
- **Frontend File:** `src/main/resources/templates/mock-interview.html`
- **API Endpoint & HTTP Method:** `POST /api/mock-interview/evaluate`
- **Controller Class & Method:** `com.placement.dsa.controller.MockInterviewController.evaluateInterview(...)`
- **Service Class & Method:** `com.placement.dsa.ai.AIServiceImpl.evaluateMockInterview(...)`
- **Source Classification:** **AI-Evaluated with Demo Fallback scoring candidates across Technical, Problem-Solving, and Communication competencies.**
- **Verification Status:** Verified via `WebControllerEndpointsTest.testMockInterviewPage()`.

---

## 3. Audit of Claim: "Past-Year MNC Interview Questions" (Rule 3)

### Audit Findings:
1. **No Direct Corporate Data Pipeline:**
   The application does not have an automated crawler, proprietary database license, or authorized data feed from companies like Amazon, Google, Microsoft, or TCS.
2. **Community-Reported Algorithmic Patterns:**
   The problems in `daily_problems` (Two Sum, Stock Buy/Sell, Kadane's Algorithm, Number of Islands, LRU Cache, Course Schedule, Trapping Rain Water, etc.) correspond to standard algorithmic paradigms that are universally documented in the public domain and frequently cited by candidates in public interview reviews (e.g., Glassdoor, LeetCode Discuss, GeeksforGeeks).
3. **Audit Conclusion & Provenance Rectification:**
   - Labeling these problems as "Official Proprietary Exam Questions" would be inaccurate and legally problematic.
   - We have established a transparent provenance data model:
     - `sourceType = SourceType.COMMUNITY_REPORTED`
     - `sourceName = "Community Reported Interview Experiences / Public Domain DSA Patterns"`
     - `roleName = "Software Development Engineer (SDE-1 / SDE-2)"`
     - `verificationStatus = "COMMUNITY_REPORTED_PATTERN"`
     - UI Badges explicitly inform students: `"Practice question inspired by interview patterns; not an official proprietary question bank."`

---

## 4. Summary Table of All 23 DSA Problems & Provenance

| ID | Title | Difficulty | Topic | Source Type | Verification Status | Target Companies |
|---|---|---|---|---|---|---|
| 1 | Two Sum | **Easy** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Google |
| 2 | Best Time to Buy and Sell Stock | **Easy** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Flipkart, TCS |
| 3 | Valid Parentheses | **Easy** | Stack | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Microsoft, Google, Adobe |
| 4 | Reverse Linked List | **Easy** | Linked List | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Infosys |
| 5 | Maximum Subarray (Kadane's) | **Medium** | Dynamic Programming | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Google, TCS |
| 6 | Longest Substring Without Repeating | **Medium** | Strings | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Adobe |
| 7 | 3Sum | **Medium** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Google, Capgemini |
| 8 | Container With Most Water | **Medium** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Flipkart, Wipro |
| 9 | Invert Binary Tree | **Easy** | Trees | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Microsoft, Infosys |
| 10 | Validate Binary Search Tree | **Medium** | Trees | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Adobe |
| 11 | Number of Islands | **Medium** | Graphs | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Google, Microsoft |
| 12 | Climbing Stairs | **Easy** | Dynamic Programming | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | TCS, Infosys, Wipro |
| 13 | Coin Change | **Medium** | Dynamic Programming | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Flipkart |
| 14 | Binary Search | **Easy** | Binary Search | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Microsoft, TCS, Accenture |
| 15 | Search in Rotated Sorted Array | **Medium** | Binary Search | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Adobe, Amazon |
| 16 | Linked List Cycle | **Easy** | Linked List | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Infosys |
| 17 | Lowest Common Ancestor of a BST | **Medium** | Trees | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Adobe, Google |
| 18 | House Robber | **Medium** | Dynamic Programming | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Microsoft, Capgemini |
| 19 | Merge Intervals | **Medium** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Amazon, Flipkart |
| 20 | Course Schedule | **Medium** | Graphs | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Microsoft, Amazon |
| 21 | Trapping Rain Water | **Hard** | Arrays | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Google, Microsoft |
| 22 | Median of Two Sorted Arrays | **Hard** | Binary Search | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Google, Microsoft, Amazon |
| 23 | Word Ladder | **Hard** | Graphs | COMMUNITY_REPORTED | COMMUNITY_REPORTED_PATTERN | Amazon, Google, Adobe |
