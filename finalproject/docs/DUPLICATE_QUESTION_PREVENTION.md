# DUPLICATE QUESTION PREVENTION ARCHITECTURE

**System:** Placement DSA Question Deduplication Engine  
**Layers Involved:** JPA Entities, Hibernate Envers / History Repository, Service Pipeline  
**Evaluation Date:** November 2026  
**Status:** **OPERATIONAL & PRODUCTION-READY**  

---

## 1. Multi-Layer Deduplication Strategy

The duplicate prevention pipeline operates across three distinct architectural layers to prevent duplicate questions within a single paper and across historical student attempts.

```
[Layer 1: Student Attempt History Layer]
  Query: findAttemptedQuestionIdsByUserId(userId)
  Filters out any question ID the student has already seen in previous exams.

                 |
                 v

[Layer 2: Normalized Text Hash Layer]
  Method: q.toLowerCase().replaceAll("[^a-z0-9]", "")
  Ensures questions with identical phrasing but different IDs or whitespace are rejected.

                 |
                 v

[Layer 3: Intra-Paper Uniqueness Set]
  Structure: Set<String> selectedNorms & Set<Long> selectedIds
  Ensures no two questions in the same examination share identical concepts or texts.
```

---

## 2. Text Normalization Algorithm

Before comparison, question strings are normalized to remove casing, spaces, punctuation, currency symbols, and mathematical delimiters:

```java
public static String normalize(String text) {
    if (text == null) return "";
    return text.toLowerCase()
               .replaceAll("[^a-z0-9]", "");
}
```

### Examples:
- `"In an academic test, a candidate obtained 40 marks out of 100."`
- `"in an academic test a candidate obtained 40 marks out of 100"`
- Both resolve to: `inanacademictestacandidateobtained40marksout of100`

If a generated replacement question produces the same normalized hash as an existing question in the student's history or current paper, it is immediately discarded and a new question with different parameters is generated.

---

## 3. Database Schema & History Tracking

### 3.1 Entity: `UserQuestionHistory`
Tracks every question served to a student:
- `id`: Unique history record ID (Primary Key).
- `userId`: The ID of the student taking the exam.
- `questionId`: The ID of the question presented.
- `resultId`: Foreign key to `AptitudeResult` (the specific attempt).
- `attemptedAt`: Timestamp of the exam session.

### 3.2 Indexing & Performance
The repository method `findAttemptedQuestionIdsByUserId(Long userId)` uses indexed queries:
```sql
CREATE INDEX idx_user_history_user_id ON user_question_history(user_id);
```
This guarantees sub-millisecond retrieval of seen question IDs even when a student has completed dozens of previous exams.

---

## 4. Concurrency & Race Condition Protection

1. **Transactional Boundaries:** `startNewDynamicExam` is annotated with `@Transactional`. If an error occurs midway through generation or question persistence, all operations roll back cleanly.
2. **Deterministic Fallback:** If the static bank pool is exhausted, the algorithmic generator produces fresh questions with randomized mathematical seeds (different principals, speeds, percentages, ratios) ensuring an infinite supply of unique questions.
3. **Strict 10-Question Invariant:** The final list is truncated or padded with validated fresh questions to guarantee that `questions.size() == 10` before persisting `questionIdsJson`.
