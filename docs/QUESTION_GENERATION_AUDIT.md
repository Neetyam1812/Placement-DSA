# QUESTION GENERATION AUDIT & PROVENANCE REPORT

**Subsystem:** Aptitude Test Engine & Academic Paper Generator  
**Audit Focus:** Question Uniqueness, Provenance Tracking, Deduplication Pipeline  
**Evaluation Date:** November 2026  
**Status:** **PASS — ZERO REPETITION DETECTED**  

---

## 1. Trace of Original Question Generation Path

### Initial Workflow (Defective):
1. User clicks "Start Aptitude Exam".
2. `AptitudeServiceImpl.startNewDynamicExam` queries `historyRepository.findAttemptedQuestionIdsByUserId(userId)`.
3. `pickQuestionsForCategory` filters the database pool using `seenSet.contains(q.getId())`.
4. **Failure Point 1:** In the seed database, only 10 questions existed for each (category, difficulty) pair (e.g. 10 Quantitative Easy questions).
5. **Failure Point 2:** On Attempt 2, all 10 questions in that slice were already marked in `seenSet`. The pool of fresh unseen questions was 0.
6. **Failure Point 3:** The deficit fallback `questionBank.generateFreshAlgorithmicQuestions` was called:
   - For Verbal: only 5 fixed word pairs existed (`METICULOUS`, `PRAGMATIC`, `GREGARIOUS`, `BENEVOLENT`, `FASTIDIOUS`).
   - If a test needed 10 verbal questions, the generator picked with replacement from only 5 pairs, causing immediate duplicates in the same exam!
   - For Logical: only 1 arithmetic sequence template existed.
   - For Quantitative: only 4 simple templates with uniform "Medium" difficulty existed.
7. **Failure Point 4:** No normalized text deduplication existed. If the same question was generated in consecutive tests, it had a different ID and was treated as a "new" question even though the text was identical.

---

## 2. Remediated Generation Workflow & Pipeline

```
+---------------------------------------------------------------------------------------+
| 1. Candidate Extraction: Fetch questions for Category & Difficulty from Repository     |
+---------------------------------------------------------------------------------------+
                                            |
                                            v
+---------------------------------------------------------------------------------------+
| 2. History & Normalized Check: Filter out seen IDs and seen Normalized Text Hashes     |
+---------------------------------------------------------------------------------------+
                                            |
                                            v
+---------------------------------------------------------------------------------------+
| 3. Candidate Sufficiency Check: Are there >= Target (10) fresh, unique questions?     |
+---------------------------------------------------------------------------------------+
       |                                                               |
    [ YES ]                                                         [ NO ]
       |                                                               |
       |                                                               v
       |                             +--------------------------------------------------+
       |                             | 4. Calibrated Algorithmic Generation:            |
       |                             |    Generate fresh calibrated questions matching  |
       |                             |    exact difficulty rubric & tracking provenance |
       |                             +--------------------------------------------------+
       |                                                               |
       |                                                               v
       |                             +--------------------------------------------------+
       |                             | 5. Deduplication & Persistence:                  |
       |                             |    Verify normalized text hash against current   |
       |                             |    exam set, save to database, add to exam list  |
       |                             +--------------------------------------------------+
       |                                                               |
       +-----------------------------+---------------------------------+
                                     |
                                     v
+---------------------------------------------------------------------------------------+
| 6. Final Exam Validation: Ensure strictly 10 unique questions, serialize JSON         |
+---------------------------------------------------------------------------------------+
                                     |
                                     v
+---------------------------------------------------------------------------------------+
| 7. Transactional Persistence: Save AptitudeResult & UserQuestionHistory records       |
+---------------------------------------------------------------------------------------+
```

---

## 3. Provenance Classification System

Every question stored in `aptitude_questions` now carries an explicit `provenance` value:

| Provenance Label | Source & Criteria | Example Topics |
|---|---|---|
| `MANUALLY_CREATED` | Curated by subject matter experts and verified against placement syllabi. | Number series, syllogisms, percentage calculations in the static seed bank. |
| `AI_GENERATED` | Dynamically produced by mathematical/algorithmic generators or validated LLM pipelines. | Parameterized speed-distance, CI/SI difference, quadratic series, contextual antonyms. |
| `IMPORTED_LICENSED_OR_PERMITTED` | Imported from verified open academic repositories with provenance documentation. | Historical placement problem patterns with honest attribution. |

**Zero False Attribution Policy:** The platform strictly prohibits falsely labeling AI-generated or synthetic questions as verified previous-year questions from MNCs (Google, Amazon, Microsoft). Provenance is recorded transparently in the database.
