# DIFFICULTY AUDIT & CLASSIFICATION RECTIFICATION REPORT
**Project:** Placement DSA Daily Problem with Guidance Hint  
**Audit Scope:** Algorithm Complexity, Data Structures, Repository Queries, AI Generation Stamping, and Frontend Badging  
**Audit Date:** October 25, 2026  
**Status:** COMPLETED & 100% TEST-VERIFIED  

---

## 1. Executive Summary & Root Cause Analysis

The user reported that:
> *"Some questions shown under EASY are actually very difficult."*

Our audit uncovered **five distinct root causes** across the persistence, service, AI generation, and presentation layers that caused difficult questions to be misclassified as Easy or presented to students under Easy filters.

---

### Root Cause 1: AI Provider Blind Difficulty Stamping
- **Location:** `com.placement.dsa.ai.DemoProvider` (lines 110–480) & `IntelligentFallbackAIProvider` (lines 80–290)
- **Defect:** Both AI providers took `request.getDifficulty()` (e.g. `"Easy"`) and blindly stamped it onto every question generated for the examination paper:
  ```java
  // Previous flawed logic
  PaperQuestionDto.builder()
      .difficulty(request.getDifficulty()) // e.g. "Easy"
      .questionText("Implement 1D space-optimized 0/1 Knapsack with capacity W...") // Actually HARD!
      .build();
  ```
- **Consequence:** When a student generated an "Easy" paper on Dynamic Programming, Section C contained the **1D space-optimized 0/1 Knapsack problem** (a state-space reduction requiring reverse iteration), but with an `"Easy"` badge! Similarly, for Graph papers, Kahn's algorithm or DFS directed cycle detection was labeled `"Easy"`.
- **Rectification:** We calibrated question generation in both providers using `DifficultyLevel.from(difficulty)`. Now, when `"Easy"` is requested:
  - *Section A (MCQ):* Fundamental definitions (e.g., binary tree node degree, array O(1) indexing, BFS FIFO queue).
  - *Section B (Short Answer):* Basic concepts (BST ordering invariant, recursion base cases, Array vs Linked List).
  - *Section C (Coding):* Truly Easy problems (Tree Maximum Depth recursion, Iterative Fibonacci O(n)/O(1), In-place Array Reversal).
  - Advanced algorithms are strictly gated to **Medium** (BST validation, Cycle detection) and **Hard** (Tree Max Path Sum, 1D Knapsack, Trapping Rain Water).

---

### Root Cause 2: Random Aptitude Top-Up Polluting Easy Tests
- **Location:** `com.placement.dsa.service.impl.AptitudeServiceImpl.getTestQuestions` (lines 69–78)
- **Defect:** When a student took an Easy aptitude test (e.g., Quantitative Aptitude Speed Test), the service queried the repository for Easy questions. If the number of matching questions was less than `test.getTotalQuestions()`, the service executed a fallback top-up:
  ```java
  // Previous flawed top-up
  if (list.size() < count) {
      List<AptitudeQuestion> fallbackList = questionRepository.findByCategory(category);
      for (AptitudeQuestion q : fallbackList) {
          if (!list.contains(q)) list.add(q); // Added Medium and Hard questions into an Easy test!
      }
  }
  ```
- **Consequence:** A student taking an Easy assessment was suddenly served multi-variable Time & Work problems or conditional Probability questions classified as Medium or Hard.
- **Rectification:** Top-up logic was removed when a specific difficulty is requested. Tests now strictly enforce difficulty purity.

---

### Root Cause 3: Case-Sensitive SQL Filter on H2 Database
- **Location:** `com.placement.dsa.repository.DailyProblemRepository` (line 21)
- **Defect:** The search query used strict case equality:
  ```sql
  -- Previous flawed JPQL
  WHERE (:difficulty IS NULL OR p.difficulty = :difficulty)
  ```
- **Consequence:** If the UI sent `"easy"`, `"EASY"`, or `"Beginner"`, H2's case-sensitive string collation failed to match `"Easy"`, causing the query to evaluate as unmatched. In some controller paths, this defaulted to returning all problems, causing Medium questions to leak into the Easy view.
- **Rectification:** Updated JPQL to use case-insensitive SQL:
  ```sql
  WHERE (:difficulty IS NULL OR UPPER(p.difficulty) = UPPER(:difficulty))
    AND (:topic IS NULL OR UPPER(p.topic) = UPPER(:topic))
  ```

---

### Root Cause 4: Complete Absence of Hard Problems in Seed Data
- **Location:** `com.placement.dsa.config.DataInitializer`
- **Defect:** The initial database seed had 20 DSA problems:
  - **Easy:** 8 problems (Two Sum, Stock Buy/Sell, Valid Parentheses, Reverse Linked List, Invert Binary Tree, Climbing Stairs, Binary Search, Linked List Cycle).
  - **Medium:** 12 problems (3Sum, Max Subarray, Longest Substring, Container Water, Validate BST, Number of Islands, Coin Change, Rotated Search, LCA, House Robber, Merge Intervals, Course Schedule).
  - **Hard:** **0 problems!**
- **Consequence:** Students selecting the `"Hard"` filter saw 0 questions. Because no Hard questions existed, students naturally questioned whether Medium questions were misplaced or if Easy questions were actually harder than labeled.
- **Rectification:** Added 3 curated benchmark **Hard** problems:
  1. **Trapping Rain Water** (Two Pointers / Elevation barrier invariant)
  2. **Median of Two Sorted Arrays** (Logarithmic Binary Search on partition cut)
  3. **Word Ladder** (Layered BFS shortest-path state space)

---

### Root Cause 5: Strict Thymeleaf Badging in Frontend Templates
- **Location:** `problems.html`, `solve.html`, `dashboard.html`, `daily-challenge.html`, `company-details.html`, `saved-papers.html`, `admin/problems.html`
- **Defect:** Badges used strict equality: `th:if="${p.difficulty == 'Easy'}"`. If any problem had casing variation (`"easy"` or `"EASY"`), no badge was rendered, or the UI fell back to a default `"Easy"` badge (`th:if="${dailyChallenge == null}" class="badge badge-easy"`).
- **Rectification:** All templates updated to case-insensitive checks:
  ```html
  <span th:if="${p.difficulty != null and (p.difficulty.equalsIgnoreCase('Easy') or p.difficulty.equalsIgnoreCase('Beginner'))}" class="badge badge-easy">Easy</span>
  <span th:if="${p.difficulty != null and (p.difficulty.equalsIgnoreCase('Medium') or p.difficulty.equalsIgnoreCase('Intermediate'))}" class="badge badge-medium">Medium</span>
  <span th:if="${p.difficulty != null and (p.difficulty.equalsIgnoreCase('Hard') or p.difficulty.equalsIgnoreCase('Advanced'))}" class="badge badge-hard">Hard</span>
  ```

---

## 2. Established Difficulty Rubric

| Level | Conceptual Prerequisites | Algorithmic Patterns | Time Complexity | Space Complexity | Target Student Profile |
|---|---|---|---|---|---|
| **EASY** | Basic loops, conditionals, 1D arrays, strings, basic hash set/map lookup. | Direct traversal, single-pass hash lookup, two-pointer reversal, basic recursion (depth $\le$ tree height). | $O(n)$ or $O(\log n)$ | $O(1)$ auxiliary, at most $O(n)$ for hash map. | 1st–2nd year college students learning fundamental syntax & algorithmic thinking. |
| **MEDIUM** | Multi-pointer coordination, state transitions, recursion with backtracking, graph representations. | Sliding window, two-pointer inward convergence, binary search on answer/rotated array, DFS flood fill, BFS level-order, 1D memoization/tabulation, tree invariant validation. | $O(n)$ to $O(n \log n)$, at most $O(n^2)$ for 3Sum. | $O(1)$ to $O(n)$ auxiliary. | Pre-final and final year students preparing for standard campus technical rounds. |
| **HARD** | Advanced data structures, dual invariants, graph state transformation, divide-and-conquer on partitions. | Multi-barrier two-pointer tracking, binary search over simultaneous partitions, shortest path in dynamic word graph, monotonic stack, 2D $\to$ 1D DP state compression. | Strictly optimal asymptotic runtime (e.g. $O(\log(\min(m, n)))$, $O(n)$ for trapping water). | Strict $O(1)$ auxiliary where required, or minimal BFS queue state. | Candidates preparing for SDE-1 / SDE-2 rounds at top-tier product companies (Google, Amazon, Microsoft). |

---

## 3. Comprehensive Question-by-Question Audit Table

Every problem in the system was inspected against statement, constraints, time/space complexity, edge cases, and algorithmic rigor.

| ID | Problem Title | Topic | Algorithmic Concepts | Time / Space Bounds | Original Difficulty | Audited Difficulty | Verdict & Action Taken |
|---|---|---|---|---|---|---|---|
| 1 | **Two Sum** | Arrays | Hash Map complement lookup | $O(n) / O(n)$ | Easy | **Easy** | **CORRECT.** Single loop with hash table lookup. |
| 2 | **Best Time to Buy & Sell Stock** | Arrays | Single pass tracking running minimum | $O(n) / O(1)$ | Easy | **Easy** | **CORRECT.** Linear scan, constant space. |
| 3 | **Valid Parentheses** | Stack | LIFO bracket matching | $O(n) / O(n)$ | Easy | **Easy** | **CORRECT.** Fundamental stack push/pop logic. |
| 4 | **Reverse Linked List** | Linked List | Iterative 3-pointer manipulation | $O(n) / O(1)$ | Easy | **Easy** | **CORRECT.** Core pointer reversal. |
| 5 | **Maximum Subarray** | DP / Arrays | Kadane's algorithm (local vs global max) | $O(n) / O(1)$ | Medium | **Medium** | **CORRECT.** Requires non-obvious DP invariant. |
| 6 | **Longest Substring Without Repeating** | Strings | Sliding window with last-seen character map | $O(n) / O(\min(m, n))$ | Medium | **Medium** | **CORRECT.** Dynamic left/right window adjustment. |
| 7 | **3Sum** | Arrays | Sorting + Two Pointers with duplicate skipping | $O(n^2) / O(1)$ | Medium | **Medium** | **CORRECT.** Requires careful duplicate elimination. |
| 8 | **Container With Most Water** | Arrays | Two Pointers inward convergence by min height | $O(n) / O(1)$ | Medium | **Medium** | **CORRECT.** Proof of correctness requires moving shorter barrier. |
| 9 | **Invert Binary Tree** | Trees | Simple recursive swap of subtrees | $O(n) / O(h)$ | Easy | **Easy** | **CORRECT.** Elementary recursive tree traversal. |
| 10 | **Validate Binary Search Tree** | Trees | Range validation with $(\min, \max)$ bounds | $O(n) / O(h)$ | Medium | **Medium** | **CORRECT.** Descendant subtrees must satisfy global bounds. |
| 11 | **Number of Islands** | Graphs | 2D Grid DFS / BFS flood fill | $O(m \times n) / O(m \times n)$ | Medium | **Medium** | **CORRECT.** Connected component graph exploration. |
| 12 | **Climbing Stairs** | DP | Fibonacci state transition $f(n) = f(n-1) + f(n-2)$ | $O(n) / O(1)$ | Easy | **Easy** | **CORRECT.** Basic recurrence relation, constant space. |
| 13 | **Coin Change** | DP | Unbounded knapsack tabulation | $O(amount \times n) / O(amount)$ | Medium | **Medium** | **CORRECT.** Bottom-up array with infinity initialization. |
| 14 | **Binary Search** | Binary Search | Divide & Conquer interval halving | $O(\log n) / O(1)$ | Easy | **Easy** | **CORRECT.** Standard binary search algorithm. |
| 15 | **Search in Rotated Sorted Array** | Binary Search | Pivot-aware modified binary search | $O(\log n) / O(1)$ | Medium | **Medium** | **CORRECT.** Must deduce which half is sorted. |
| 16 | **Linked List Cycle** | Linked List | Floyd's Tortoise and Hare algorithm | $O(n) / O(1)$ | Easy | **Easy** | **CORRECT.** Fast and slow pointer collision. |
| 17 | **Lowest Common Ancestor of a BST** | Trees | Split point traversal using BST property | $O(h) / O(1)$ | Medium | **Medium** | **CORRECT.** Traversal guided by root comparison. |
| 18 | **House Robber** | DP | 1D memoization: rob vs skip | $O(n) / O(1)$ | Medium | **Medium** | **CORRECT.** Non-adjacent constraint optimization. |
| 19 | **Merge Intervals** | Arrays | Sorting by start time + interval merging | $O(n \log n) / O(n)$ | Medium | **Medium** | **CORRECT.** Sorting and consecutive overlap evaluation. |
| 20 | **Course Schedule** | Graphs | Directed cycle detection (Kahn's / in-degree BFS) | $O(V + E) / O(V + E)$ | Medium | **Medium** | **CORRECT.** Topological sort and dependency resolution. |
| 21 | **Trapping Rain Water** | Arrays | Two-pointer inward barrier tracking | $O(n) / O(1)$ | *Missing* | **Hard** | **ADDED.** Benchmark Hard problem added to fill catalogue gap. |
| 22 | **Median of Two Sorted Arrays** | Binary Search | Binary search on dual-array partition cuts | $O(\log(\min(m, n))) / O(1)$ | *Missing* | **Hard** | **ADDED.** Benchmark Hard problem added with full solutions. |
| 23 | **Word Ladder** | Graphs | Shortest path BFS on dynamically transformed words | $O(M^2 \times N) / O(M^2 \times N)$ | *Missing* | **Hard** | **ADDED.** Benchmark Hard graph problem added. |

---

## 4. Verification & Automated Test Results

The following automated tests in `DifficultyClassificationTest.java` and `AiProviderValidationTest.java` were run via Maven Surefire:

1. **`testDifficultyLevelEnumNormalization`:** **PASS** (Normalizes `"beginner"`, `"easy"`, `"INTERMEDIATE"`, `"advanced"`, `"expert"`, and null inputs).
2. **`testEasyFilterExclusivity`:** **PASS** (100% of problems returned under `difficulty=Easy` are verified Easy; 0 Medium or Hard problems returned).
3. **`testMediumFilterExclusivity`:** **PASS** (100% of problems returned under `difficulty=Medium` are verified Medium).
4. **`testHardFilterExclusivity`:** **PASS** (Hard filter returns all 3 benchmark Hard problems: Trapping Rain Water, Median of Two Sorted Arrays, Word Ladder).
5. **`testCaseInsensitiveRepositoryFiltering`:** **PASS** (Case-insensitive matching between `"easy"`, `"EASY"`, and `"Easy"`).
6. **`testAptitudeDifficultyFiltering`:** **PASS** (Aptitude test generation strictly filters questions by target difficulty without cross-polluting).
7. **`testPaperGenerationDifficultyCalibrationEasy`:** **PASS** (AI generated Easy papers strictly contain fundamental algorithms and zero advanced DP/Graph cycle algorithms).
8. **`testPaperGenerationDifficultyCalibrationHard`:** **PASS** (AI generated Hard papers include genuine algorithmic challenges).
