# AI Prompt and Response Validation Report

**Date:** November 20, 2026  
**Project:** Placement DSA  
**Status:** IMPLEMENTED & PASSING AUTOMATED VERIFICATION  

---

## 1. Prompt Specification (`PromptTemplates.java`)

The AI prompt is constructed using strict academic research guidelines and passes the user's actual topic, subject, academic level, difficulty, and language:

```text
You are an expert academic research paper author and computer science educator.

Generate a comprehensive, publication-grade structured academic research paper and evaluation module using the following parameters:
Topic: {topic}
Subject: {subject}
Academic Level: {academicLevel}
Difficulty: {difficulty}
Language: {language}
Paper Type: {paperType}
Citation Style: {citationStyle}
Question Count: {questionCount}
Total Marks: {totalMarks}
Duration: {durationMinutes} minutes

CRITICAL REQUIREMENTS:
1. The output MUST be a complete, structured academic paper, NOT just a list of repeated questions.
2. Follow the requested academic structure:
   - Title: Distinct, formal, topic-specific academic title.
   - Abstract: Concise, scholarly summary covering problem motivation, theoretical scope, methodology, and primary insights (120-250 words).
   - Keywords: 4-6 specific, academic domain terms.
   - Introduction: Comprehensive context, historical foundation, problem formulation, significance, and roadmap.
   - Main Body Sections: 3 to 4 in-depth technical sections covering formal properties, algorithmic analysis, operational mechanics, and asymptotic proofs.
   - Discussion / Analysis: Critical evaluation, comparative analysis against alternative paradigms, and engineering trade-offs.
   - Conclusion: Synthesis of theoretical and practical conclusions and future research trajectories.
   - References: Real, traceable academic literature in requested format. Never invent nonexistent citations.
   - Questions: Evaluation questions calibrated to difficulty across requested formats.
```

---

## 2. Multi-Layer Output Validation (`AIServiceImpl.java`)

Before saving or returning any generated paper, `AIServiceImpl.validateStructuredPaper` enforces 5 validation layers:

1. **Mandatory Academic Structure Check:**
   - Non-null, non-blank `title`
   - Non-null, non-blank `abstractText`
   - Non-null, non-blank `introduction`
   - Non-empty `sections` (minimum 3 sections)
   - Non-null, non-blank `conclusion`

2. **Section Integrity & Duplicate Detection:**
   - Validates that every section has a non-empty heading and $\ge 30$ characters of content.
   - Enforces unique section headings via a normalized set (`uniqueHeadings.add(...)`).
   - Detects repeated paragraphs using content fingerprinting.

3. **Topic & Subject Relevance:**
   - Scans title, abstract, and introduction to verify presence of keywords from the user's requested topic. Rejects off-topic or hallucinated responses.

4. **Difficulty Consistency:**
   - Verifies that the difficulty rating matches the requested tier (Easy, Medium, Hard).

5. **Bounded Retries:**
   - If validation fails or the remote provider fails, the system executes up to 2 automatic retries using the local deterministic engine.
   - If retries are exhausted, an actionable `IllegalStateException` is thrown; malformed content is never saved to the database.
