# Aptitude Question Generation & Deduplication Engine

## 1. Overview

The Aptitude Examination System utilizes a dual-tier question sourcing and generation architecture:
1. **Tier 1: Pre-seeded Verified Placement Question Bank (90 Questions)**:
   - 30 Quantitative Aptitude questions (10 Easy, 10 Medium, 10 Hard)
   - 30 Logical Reasoning questions (10 Easy, 10 Medium, 10 Hard)
   - 30 Verbal Ability questions (10 Easy, 10 Medium, 10 Hard)
2. **Tier 2: Algorithmic Dynamic Question Generator**:
   - Runs on-demand if a student exhausts all pre-seeded questions in a given category and difficulty.
   - Generates randomized numerical parameters, mathematically validated options, clean integer solutions, and verified step-by-step explanations.

---

## 2. Deduplication & Anti-Repetition Mechanism

### 2.1 Question History Tracking
Each time a test is initiated, the system executes:
```java
List<Long> seenQuestionIds = historyRepository.findAttemptedQuestionIdsByUserId(user.getId());
```
When querying candidate questions for the new paper:
```java
List<AptitudeQuestion> freshUnseen = pool.stream()
        .filter(q -> !seenSet.contains(q.getId()))
        .collect(Collectors.toList());
```

### 2.2 Consecutive Attempt Verification
In automated test `testNewPaperEveryTimeAndNoImmediateRepetition`:
- Student starts Attempt 1 (10 questions).
- Student starts Attempt 2 in the same category (10 questions).
- Set intersection between Question IDs of Attempt 1 and Attempt 2 evaluates strictly to `0`.

---

## 3. Question Bank Distribution

### Quantitative Aptitude
- **Easy**: Basic percentages, simple profit & loss, basic simple interest, single-step averages, ratios, speed-distance-time, LCM, fractions, retail discount.
- **Medium**: Pipes and cisterns, train crossing stationary objects, markup with discount, compound interest (2 years), mixtures and alligations, word permutations (repeated letters), card probability, age problems, boats and streams, clock angles.
- **Hard**: Two-dice probability (even product), committee selection with gender constraints, trains departing simultaneously towards each other, CI vs SI 3-year difference formula, 3-person wage sharing with varying rates, sprint races with distance/time leads, volume conservation (sphere into cone), 3-pipe system with drainage, arithmetic progressions (sum of 20 terms), election margin percentage.

### Logical Reasoning
- **Easy**: Multiply-by-2 series, skip-1 letter series, alphabetical position coding, right-angle direction turns, profession analogies, basic mother/daughter blood relations, fruit vs vegetable odd one out, linear row ranking, calendar day arithmetic, opposite face of a standard die.
- **Medium**: Two-premise syllogisms (All-All), `(2n + 1)` number series, direct substitution word-cipher, square trajectory distance, coded blood relations (`P + R - Q`), circular seating arrangement (6 persons), Venn diagrams (Doctors/Lawyers/Professionals), statement and assumptions, data sufficiency, square analogies (`n : n^2`).
- **Hard**: Three-premise negative syllogisms, square table seating with inward/outward orientations, Knight and Knave binary logic puzzle, word-number rearrangement machine, 7-floor building puzzle with odd/even parity, critical reasoning argument weakening, municipal flood course of action, multi-generation coded blood relations, formal deductive logic contrapositives, four-suspect truth-teller puzzle.

### Verbal Ability
- **Easy**: Synonyms (Candid -> Frank), Antonyms (Expand -> Contract), Spelling (Accommodation), Prepositions (residing since 2018), Idioms (Break a leg), Subject-verb agreement with neither/nor (were), One-word substitution (Lexicographer), Prepositions (skilled at), Active to passive voice, Conjunction contrast (Although -> persevered).
- **Medium**: Synonyms (Ephemeral -> Transient), Antonyms (Meticulous -> Careless), Spotting errors ("One of the student"), Sentence correction (senior to me), Idioms (To cry wolf), Correlative conjunctions (No sooner ... than), Verbal analogies (Novice : Expert :: Juvenile : Adult), Para jumbles (4-sentence sequencing), Collective nouns divided in opinion (were), Contextual vocabulary (Lucid).
- **Hard**: Antonyms (Obfuscate -> Elucidate), Contextual vocabulary (Ubiquitous), Grammatical parallelism with noun series, Sentence completion with dual blanks (dogmatic ... undermined), Vocabulary (Querulous), Inverted subjunctive mood ("Had the team received..."), Figures of speech (Personification), Reading comprehension tone analysis (Objective and detached), Vocabulary (Arbitrary), Punctuation with non-restrictive participial phrases.

---

## 4. Algorithmic Question Generator Logic

When required, `AptitudeQuestionBank.generateFreshAlgorithmicQuestions()` generates:
1. **Dynamic Percentages**: Formula `(scored / total) * 100` with clean multiples.
2. **Dynamic Profit & Loss**: Controlled cost price and profit percentage ensuring integer selling price.
3. **Dynamic Simple Interest**: Integer principal, rate (4-7%), and time (2-4 years) producing round dollar amounts.
4. **Dynamic Speed-Distance-Time**: Standard speeds (40-90 km/h) and durations (2-5 hours).
5. **Dynamic Progressions**: Arithmetic sequences with randomized start and step parameters.
6. **Dynamic Vocabulary**: Curated pairs of antonyms with randomized distractors.

All dynamically generated questions are validated, enriched with explanation text, saved to the database, and assigned unique persistent IDs before the examination begins.

