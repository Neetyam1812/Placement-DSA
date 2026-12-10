# Authority Scoring & Evaluation Rubric Documentation

This document specifies the authoritative backend scoring, answer classification, percentage calculation formulas, and final placement result determination for **Placement DSA Daily Problem with Guidance Hint**.

---

## 1. Single Authoritative Backend Evaluation Architecture

Frontend calculations are strictly non-authoritative. All evaluation, scoring, and percentage aggregations are performed deterministically by `com.placement.dsa.service.impl.MockInterviewServiceImpl` and persisted in the `mock_interviews` and `mock_interview_questions` database entities.

```
Candidate Voice/Text Input
       │
       ▼
Web Speech Recognition (STT) / TextInput
       │
       ▼
POST /api/interview/{id}/chat
       │
       ▼
[MockInterviewServiceImpl.handleChatMessage]
 ├── Classify Answer: CORRECT | PARTIALLY_CORRECT | INCORRECT | UNANSWERED
 ├── Assign Question Score (0 to 100)
 ├── Save into MockInterviewQuestion
 └── Provide Adaptive Follow-up
       │
       ▼
POST /api/interview/{id}/end
       │
       ▼
[MockInterviewServiceImpl.finalizeInterview]
 ├── Compute Evaluated Count: EVALUATED = CORRECT + PARTIAL + INCORRECT
 ├── Calculate Correct %, Partial %, and Wrong % (Normalized to 100% ± 1%)
 ├── Compute Average Answer Score
 ├── Calculate 5-Category Weighted Scores (25%, 25%, 20%, 15%, 15%)
 ├── Determine Final Verdict: PASS | NEEDS_IMPROVEMENT | FAIL
 └── Persist to DB & Return Authoritative MockInterviewDto
```

---

## 2. Answer Classification Criteria

Every interview question answered by the student is classified into exactly one of four states:

| Classification | Point Scale | Rubric Criteria |
|---|---|---|
| **CORRECT** | 100 points | Technically accurate, mentions key data structures, optimal asymptotic time and space complexities (Big-O), boundary condition analysis, and clear conceptual reasoning. |
| **PARTIALLY_CORRECT** | 60–65 points | Correct general intuition and foundational logic, but lacks complexity analysis, fails to handle edge cases, or omits key trade-offs. |
| **INCORRECT** | 0 points | Off-target, factually incorrect, or candidate explicitly states "I don't know", "skip", or "no idea". Honesty is appreciated and topic is routed to the candidate's personalized study plan. |
| **UNANSWERED** | 0 points | Question was skipped or interview was concluded before attempting. Tracked separately; never counted as correct or evaluated. |

---

## 3. Mathematical Percentage Formulations

### Definition of Evaluated Questions:
$$\text{EVALUATED} = \text{CORRECT} + \text{PARTIALLY\_CORRECT} + \text{INCORRECT}$$

### Correct Percentage:
$$\text{Correct \%} = \left(\frac{\text{CORRECT}}{\text{EVALUATED}}\right) \times 100$$

### Partially Correct Percentage:
$$\text{Partially Correct \%} = \left(\frac{\text{PARTIALLY\_CORRECT}}{\text{EVALUATED}}\right) \times 100$$

### Incorrect Percentage:
$$\text{Wrong \%} = \left(\frac{\text{INCORRECT}}{\text{EVALUATED}}\right) \times 100$$

### Normalization Rule:
$$\text{Correct \%} + \text{Partially Correct \%} + \text{Wrong \%} = 100\% \quad (\pm 1.0\% \text{ rounding tolerance})$$

### Edge Cases:
- **If $\text{EVALUATED} = 0$**: Displays `"Not enough evaluated answers"`. Percentages are set to `0.0%`, avoiding any division by zero.
- **Unanswered Count**: Displayed separately as $\text{UNANSWERED}$. It is never counted toward evaluated accuracy.

### Average Answer Score:
$$\text{Average Answer Score} = \frac{\sum \text{Earned Points}}{\text{TOTAL\_QUESTIONS}}$$

---

## 4. 5-Category Weighted Performance Rubric

Performance is analyzed across five essential industry placement pillars:

| Category | Weight | Description |
|---|---|---|
| **Technical Knowledge** | **25%** | Language internals, OOP principles, runtime memory model, concurrency, and architectural mechanics. |
| **Problem Solving** | **25%** | Logical reasoning, algorithmic approach, divide-and-conquer strategy, and trade-off formulation. |
| **DSA Understanding** | **20%** | Accurate data structure selection (Trees, Graphs, Hash Tables, Heaps), asymptotic time/space proofs. |
| **Communication** | **15%** | Clarity of thought verbalization, structured answers, professional presentation, and listening comprehension. |
| **Conceptual Clarity** | **15%** | Deep foundational grasp versus rote memorization, real-world applicability, and design trade-offs. |

### Overall Weighted Score Calculation:
$$\text{Overall Score} = (\text{Tech} \times 0.25) + (\text{ProblemSolving} \times 0.25) + (\text{DSA} \times 0.20) + (\text{Communication} \times 0.15) + (\text{ConceptualClarity} \times 0.15)$$

---

## 5. Result Thresholds & Placement Readiness Verdict

| Overall Score | Minimum Tech Score | Verdict | Description |
|---|---|---|---|
| **75.0 – 100.0%** | $\ge 60.0\%$ | **PASS** | Placement Ready. Candidate demonstrates high technical and problem-solving aptitude for MNC interviews. |
| **50.0 – 74.9%** | Any | **NEEDS_IMPROVEMENT** | Foundational aptitude established. Needs refinement on edge-case testing, space-time proofs, and deeper system architecture. |
| **0.0 – 49.9%** | Any | **FAIL** | Core concepts require revision. Practice recommended on Placement DSA Daily Challenge. |

---

## 6. Verification and Automated Test Coverage

Verified via automated JUnit test suite in `com.placement.dsa.MockInterviewScoringTest`:
- `testAllCorrectAnswers`: 100% correct, 0% partial, 0% wrong -> PASS
- `testAllWrongAnswers`: 0% correct, 0% partial, 100% wrong -> FAIL
- `testAllPartiallyCorrectAnswers`: 0% correct, 100% partial, 0% wrong -> NEEDS_IMPROVEMENT
- `testMixedAnswersExactPercentages`: 6 correct, 2 partial, 2 wrong -> 60% correct, 20% partial, 20% wrong (Sum = 100%)
- `testUnansweredQuestionsHandledSeparately`: Unanswered questions tracked cleanly in separate metric
- `testZeroEvaluatedQuestions`: Zero evaluated answers handled without arithmetic exception, returns FAIL

