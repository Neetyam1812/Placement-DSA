# Aptitude Examination System — Architectural & Quality Audit

## 1. Executive Summary

This document presents the architectural audit, workflow analysis, and feature verification for the **Dynamic Aptitude Examination System** in the Placement DSA application.

Prior to this upgrade, the website hosted only 9 static questions and a generic mock exam table that displayed identical questions on every attempt without session tracking, per-user deduplication, or strict 10-question constraints.

The upgraded system introduces:
1. **Four distinct examination categories**:
   - Logical Reasoning (LR)
   - Verbal Ability
   - Quantitative Aptitude
   - Mixed Aptitude Test (balanced 4 Quant, 3 Logical, 3 Verbal)
2. **Guaranteed Exactly 10 Questions**: Every test has strictly 10 questions.
3. **Fresh Paper on Every Attempt**: Question history tracking ensures that consecutive attempts by the same student receive fresh, unseen questions.
4. **Backend-Synchronized Timer**: 15-minute countdown managed with persistent timestamps (`startTime`, `expiryTime`) on the server to prevent reset upon browser refresh.
5. **Palette Navigation with Five Status States**:
   - Not Visited (Gray)
   - Answered (Green)
   - Not Answered (Red)
   - Marked for Review (Purple)
   - Answered & Marked for Review (Dual Green/Purple Gradient)
6. **Strict Mathematical Percentages**:
   - `Correct % = (Correct / 10) * 100`
   - `Wrong % = (Wrong / 10) * 100`
   - `Unanswered % = (Unanswered / 10) * 100`
   - Sum equals strictly `100.0%`.
7. **Comprehensive Scorecard & Explanations**: Detailed question-by-question review with verified correct keys and step-by-step mathematical/logical reasoning.
8. **Persistent Examination History**: All attempts saved in the database with timestamps, scores, percentages, and topic breakdowns.

---

## 2. Component Inventory

| Component | File Path | Purpose |
|---|---|---|
| **Entity** | `src/main/java/com/placement/dsa/entity/AptitudeQuestion.java` | MCQ statement, 4 options, verified correct key, category, subtopic, difficulty. |
| **Entity** | `src/main/java/com/placement/dsa/entity/AptitudeResult.java` | Exam attempt state, 10-question ID list, answers, scores, percentages, timer timestamps. |
| **Entity** | `src/main/java/com/placement/dsa/entity/UserQuestionHistory.java` | Tracks per-user question exposure across attempts to prevent repetitions. |
| **Repository** | `src/main/java/com/placement/dsa/repository/AptitudeQuestionRepository.java` | Category, difficulty, and exclusion queries (`id NOT IN :excludedIds`). |
| **Repository** | `src/main/java/com/placement/dsa/repository/UserQuestionHistoryRepository.java` | History tracking queries by student ID. |
| **Repository** | `src/main/java/com/placement/dsa/repository/AptitudeResultRepository.java` | Persistence and retrieval of user exam attempts. |
| **Question Bank** | `src/main/java/com/placement/dsa/service/AptitudeQuestionBank.java` | 90 verified placement questions + algorithmic dynamic question generator. |
| **Service** | `src/main/java/com/placement/dsa/service/impl/AptitudeServiceImpl.java` | Core business logic: fresh paper assembly, timing, grading, percentage calculations. |
| **REST Controller** | `src/main/java/com/placement/dsa/controller/AptitudeController.java` | Endpoints: `/start`, `/exam/{id}`, `/exam/{id}/submit`, `/exam/{id}/result`. |
| **Web Controller** | `src/main/java/com/placement/dsa/controller/WebController.java` | Web views: `/aptitude`, `/aptitude/exam/{id}`, `/aptitude/result/{id}`, `/aptitude/history`. |
| **View (Hub)** | `src/main/resources/templates/aptitude.html` | Category cards, difficulty selector, quick start forms, recent attempts summary. |
| **View (Exam)** | `src/main/resources/templates/aptitude-test.html` | Live 15-min examination UI with question palette, radio cards, review toggle, timer. |
| **View (Result)** | `src/main/resources/templates/aptitude-result.html` | Scorecard hero, 4 metric boxes (sum 100%), 10 question reviews, explanations. |
| **View (History)** | `src/main/resources/templates/aptitude-history.html` | Chronological log of student attempts with scores, percentages, and scorecard links. |

---

## 3. Workflow Verification

```mermaid
flowchart TD
    A["Student visits /aptitude"] --> B["Selects Category & Difficulty"]
    B --> C["POST /api/aptitude/start"]
    C --> D["Query UserQuestionHistory for seen question IDs"]
    D --> E["Select 10 fresh, unseen questions from 90+ verified bank"]
    E -->|If pool exhausted| F["Generate fresh algorithmic questions"]
    E --> G["Record question IDs in UserQuestionHistory"]
    F --> G
    G --> H["Save AptitudeResult with startTime & expiryTime (+15m)"]
    H --> I["Redirect to /aptitude/exam/{id}"]
    I --> J["Interactive Examination UI with 15-min live timer"]
    J --> K["Student navigates questions, selects options, marks review"]
    K --> L["Submit Assessment / Timer Expiry Auto-Submit"]
    L --> M["Backend grades answers, calculates exact percentages"]
    M --> N["Save result as COMPLETED, update StudentProgress"]
    N --> O["Redirect to /aptitude/result/{id}"]
```

---

## 4. Requirement Verification Matrix

| Requirement | Implementation Details | Status |
|---|---|---|
| **4 Categories** | Quantitative Aptitude, Logical Reasoning, Verbal Ability, Mixed Aptitude Test | **PASS** |
| **Exactly 10 Questions** | Server strictly selects or generates 10 questions; never fewer, never more | **PASS** |
| **New Paper Every Time** | `UserQuestionHistoryRepository` filters out previously attempted question IDs | **PASS** |
| **Difficulty Selection** | Easy, Medium, Hard, and Mixed Difficulty options supported and validated | **PASS** |
| **Examination Interface** | Palette (1-10), status colors (5 states), Prev/Next/Clear/Review controls | **PASS** |
| **Backend Timer** | Stored `startTime` and `expiryTime` (15 mins) on server; persists across reload | **PASS** |
| **Scoring & Percentages** | Correct% + Wrong% + Unanswered% = strictly 100.0%; +1 mark per correct | **PASS** |
| **Detailed Scorecard** | Total score, accuracy, performance status, 10 detailed explanations | **PASS** |
| **Exam History** | Chronological log on `/aptitude/history`, never overwrites past records | **PASS** |
| **Automated Testing** | 10 dedicated automated integration tests in `AptitudeExaminationTest.java` | **PASS** |

