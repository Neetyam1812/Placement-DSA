# QUESTION DIFFICULTY CALIBRATION GUIDELINES & RUBRIC

**Subsystem:** Placement DSA Question Classification & Scoring Engine  
**Standards:** Campus Placement Recruitment & Competitive Technical Assessments  
**Evaluation Date:** November 2026  
**Status:** **CALIBRATION COMPLETE & VERIFIED**  

---

## 1. Mathematical Complexity Rubric

Questions are evaluated against a standardized 10-point complexity scale stored in `AptitudeQuestion.complexityScore`:

| Level | Score Range | Expected Solving Time | Target Audience | Cognitive Dimension |
|---|---|---|---|---|
| **Easy** | **1 – 3** | **30 – 45 seconds** | Beginner students starting preparation | Direct recall, single-step arithmetic, basic recognition |
| **Medium** | **4 – 6** | **60 – 90 seconds** | Standard campus placement candidate | Multi-step reasoning, intermediate deduction, two-stage math |
| **Hard** | **7 – 10** | **100 – 180 seconds** | Top-tier tech placement candidates | Conditional constraints, non-linear patterns, GRE-level vocab |

---

## 2. Topic-by-Topic Difficulty Calibration Standards

### 2.1 Quantitative Aptitude

#### Easy (Complexity 1-3)
- **Characteristics:** Exactly one arithmetic step; whole-number answers or basic fractions; direct formulas.
- **Rules:** No simultaneous equations, no quadratic forms, no trick phrasing.
- **Examples:**
  - *"A student scores 45 out of 60. What percentage is that?"* -> `(45/60)*100 = 75%`.
  - *"A car covers 180 km in 3 hours. What is its speed?"* -> `180 / 3 = 60 km/h`.
  - *"Divide $100 between A and B in 2:3 ratio."* -> `1 part = $20, A = $40`.

#### Medium (Complexity 4-6)
- **Characteristics:** 2 to 3 reasoning steps; application of standard placement techniques; moderate arithmetic.
- **Rules:** Standard formulas with multiple dependent stages.
- **Examples:**
  - *"A takes 15 days, B takes 20 days. How many days working together?"* -> `(15*20)/(15+20) = 8.6 days`.
  - *"A retailer marks goods up by 40% and offers 15% discount. What is the net profit?"* -> `100 -> 140 -> 119 => 19%`.
  - *"Round trip at 40 km/h and 60 km/h. Average speed?"* -> Harmonic mean: `(2*40*60)/(40+60) = 48 km/h`.

#### Hard (Complexity 7-10)
- **Characteristics:** Multi-condition equations, quadratic relations, relative motion with unit conversions.
- **Rules:** Requires strategic problem reformulation and deep conceptual knowledge.
- **Examples:**
  - *"Difference between CI and SI on principal $P for 2 years is $D. Find R."* -> `D = P*(R/100)^2`.
  - *"Two trains of lengths 180m and 120m at 70 km/h and 50 km/h in opposite directions. Crossing time?"* -> Unit conversion to m/s, sum of lengths, relative opposing speed.
  - *"Pipes A and B fill, drainage pipe C leaks. Simultaneous operation filling time."* -> Negative fractional balance.

---

### 2.2 Logical Reasoning

#### Easy (Complexity 1-3)
- **Characteristics:** Constant arithmetic difference (+3, +5); direct letter shifts (+1, +2); single-hop direction problems.
- **Examples:**
  - *"Progression: 5, 9, 13, 17, ?"* -> Common difference is +4. Next term = 21.
  - *"Letter series: A, C, E, G, ?"* -> Skip one letter. Next = I.

#### Medium (Complexity 4-6)
- **Characteristics:** Alternating two-series progressions; standard cipher shifts (+3); two-statement syllogisms; blood relation with one degree of separation.
- **Examples:**
  - *"Cipher where FRAME is shifted by +3. Encode BLOCK."*
  - *"Syllogism: All engineers are problem solvers. Some problem solvers are designers."*

#### Hard (Complexity 7-10)
- **Characteristics:** Square/cube difference progressions; multi-variable circular seating arrangements; complex deductive puzzles.
- **Examples:**
  - *"Progression: 4, 9, 16, 25, ?"* -> Successive squares of consecutive integers.
  - *"6 executives seated around a circular table facing center with 4 relational constraints."*

---

### 2.3 Verbal Ability

#### Easy (Complexity 1-3)
- **Characteristics:** High-frequency everyday vocabulary; basic antonyms/synonyms; simple subject-verb agreement.
- **Examples:**
  - *Antonym of "ABUNDANT"* -> "Scarce".
  - *Antonym of "COURTEOUS"* -> "Rude".

#### Medium (Complexity 4-6)
- **Characteristics:** Standard placement recruitment vocabulary; contextual fill-in-the-blanks; idiom comprehension.
- **Examples:**
  - *Antonym of "PRAGMATIC"* -> "Idealistic".
  - *Antonym of "METICULOUS"* -> "Careless".

#### Hard (Complexity 7-10)
- **Characteristics:** Scholarly GRE/GMAT academic vocabulary; complex sentence structure; rhetorical tone analysis.
- **Examples:**
  - *Antonym of "ESOTERIC"* -> "Commonplace".
  - *Antonym of "OBFUSCATE"* -> "Elucidate".
  - *Subjunctive mood inversion:* *"Had the team received telemetry sooner, the outage would have been averted."*

---

## 3. Mixed Difficulty Distribution

When an exam is generated with `difficulty = "Mixed"`, the 10 questions are distributed systematically:
- **Easy:** 3 or 4 questions (Complexity 1-3)
- **Medium:** 3 or 4 questions (Complexity 4-6)
- **Hard:** 3 questions (Complexity 7-10)

This guarantees that a Mixed exam provides a balanced assessment representing real campus placement aptitude rounds.
