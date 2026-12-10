# MOCK INTERVIEW ENGINE ARCHITECTURE
**Component:** Real-Time AI Human Voice Interviewer  
**Platform:** Placement DSA Daily Problem with Guidance Hint  
**Status:** IMPLEMENTED & VERIFIED  

---

## 1. System Architecture Diagram

```
                                  +------------------------------------+
                                  |         Student Browser UI         |
                                  |   (Thymeleaf + Bootstrap + JS)     |
                                  +------------------------------------+
                                            |                  ^
                      1. POST /api/interview/start             | 2. Redirect /mock-interview/{id}
                                            v                  |
                                  +------------------------------------+
                                  |      MockInterviewController       |
                                  +------------------------------------+
                                            |
                                            v
                                  +------------------------------------+
                                  |      MockInterviewServiceImpl      |
                                  +------------------------------------+
                                       |                         |
               +-----------------------+                         +-----------------------+
               v                                                                         v
   +------------------------+                                                +------------------------+
   | MockInterviewRepository|                                                |  Interview Question    |
   |   (Saves Session)      |                                                |      Generator         |
   +------------------------+                                                +------------------------+
               |                                                                         |
               +-----------------------------------+-------------------------------------+
                                                   |
                                                   v
                                      +--------------------------+
                                      |    Database (MySQL/H2)   |
                                      +--------------------------+
```

---

## 2. Real-Time Conversational Flow

```
   Student Browser                                     Backend Server
        |                                                     |
        |--- 1. Click "Enter Interview Room" ---------------->|
        |    POST /api/interview/start                        | (Persists MockInterview & questions)
        |<-- Returns {success: true, interviewId: 101} -------|
        |                                                     |
        |--- 2. GET /mock-interview/101 --------------------->|
        |<-- Returns mock-interview-room.html ----------------|
        |                                                     |
        |--- 3. Click "Start Interview" --------------------->|
        |    POST /api/interview/101/chat ("__START__")       |
        |<-- Returns Welcome Greeting + Question 1 -----------|
        |    (Avatar pulses, SpeechSynthesis speaks aloud)    |
        |                                                     |
        |=== 4. Student Speaks via Microphone (Web Speech API)|
        |    Audio -> Speech-to-Text -> Live Transcript       |
        |                                                     |
        |--- 5. Candidate Answer Transcribed ---------------->|
        |    POST /api/interview/101/chat ("Answer Text")     |
        |                                                     | (Evaluates answer, checks keywords,
        |                                                     |  records score, picks next question)
        |<-- Returns AI Praise/Guiding Question + Question 2 -|
        |    (Avatar animates, speaks next question aloud)    |
        |                                                     |
        |=== 6. (Iterates through all questions) =============|
        |                                                     |
        |--- 7. Final Question Answered / End Interview ----->|
        |    POST /api/interview/101/end                      |
        |                                                     | (Calculates weighted 5-category score,
        |                                                     |  determines PASS/NEEDS_IMPROVEMENT/FAIL,
        |                                                     |  updates student placement readiness)
        |<-- Returns Complete Evaluation Scorecard -----------|
        |    (Displays Evaluation Modal with Breakdown)       |
```

---

## 3. Evaluation Rubric & Scoring Formula

In accordance with Section 10 of the Master Execution Prompt, candidate performance is evaluated across five weighted categories:

| Category | Weight | Description |
|---|---|---|
| **Technical Knowledge** | 25% | Core syntax, platform internals, memory layout, system concepts |
| **Problem Solving** | 25% | Algorithmic intuition, edge case recognition, optimization strategy |
| **DSA Understanding** | 20% | Correct data structure selection, asymptotic time & space bounds ($O(n)$, $O(\log n)$) |
| **Communication** | 15% | Structured explanation, articulation of trade-offs, professional clarity |
| **Conceptual Clarity** | 15% | Depth of foundational understanding, avoidance of rote buzzwords |

### Mathematical Formula:
$$\text{Overall Score} = (T \times 0.25) + (PS \times 0.25) + (DSA \times 0.20) + (C \times 0.15) + (CC \times 0.15)$$

### Result Classification:
- **PASS:** Overall Score $\ge 75.0\%$ **AND** Technical Knowledge $\ge 60.0\%$
- **NEEDS IMPROVEMENT:** Overall Score $\ge 50.0\%$ and $< 75.0\%$
- **FAIL:** Overall Score $< 50.0\%$

> **Disclaimer Displayed in UI:**  
> *"This is an AI-generated practice assessment, not an official company hiring decision."*

---

## 4. Database Persistence Model

### Table `mock_interviews`:
- `id` (BIGINT, Primary Key, Auto-increment)
- `user_id` (BIGINT, Foreign Key to `users`)
- `company_name` (VARCHAR) — e.g., Microsoft, Google, Amazon, TCS
- `interview_type` (VARCHAR) — Technical, DSA, HR, System Design
- `difficulty` (VARCHAR) — Easy, Medium, Hard
- `duration_minutes` (INT) — 10, 20, 30, 45 minutes
- `interview_mode` (VARCHAR) — voice, voice_transcript, text
- `technical_score`, `problem_solving_score`, `dsa_score`, `communication_score`, `conceptual_clarity_score`, `overall_score` (DOUBLE)
- `result` (VARCHAR) — PASS, NEEDS_IMPROVEMENT, FAIL, PENDING
- `status` (VARCHAR) — IN_PROGRESS, COMPLETED
- `feedback`, `strengths`, `improvements`, `study_plan`, `transcript` (TEXT)
- `date`, `end_time` (TIMESTAMP)

### Table `mock_interview_questions`:
- `id` (BIGINT, Primary Key, Auto-increment)
- `mock_interview_id` (BIGINT, Foreign Key to `mock_interviews`)
- `question_number` (INT)
- `question_text` (TEXT)
- `student_answer` (TEXT)
- `ai_feedback` (TEXT)
- `score` (DOUBLE)

