# Academic Paper Generator Audit Report

**Date:** November 20, 2026  
**Project:** Placement DSA  
**Auditor:** Senior Full-Stack Software Engineer & AI Integration Architect  
**Status:** AUDITED & ROOT CAUSES IDENTIFIED  

---

## 1. Issue Description

When students generated an academic paper via the AI Academic Paper Generator, the output previously repeated examination questions rather than synthesizing a publication-grade, structured academic research paper.

---

## 2. Full Workflow Trace

```mermaid
flowchart TD
    A["Frontend Form (paper-generator.html)"] -->|"POST JSON /api/papers/generate"| B["AcademicPaperController.generatePaper"]
    B -->|"Validate & Delegate"| C["AcademicPaperServiceImpl.generateAndSavePaper"]
    C -->|"Call AIService"| D["AIServiceImpl.generatePaper"]
    D -->|"Select Provider"| E["DemoProvider / GeminiProvider / OpenAIProvider"]
    E -->|"Build Prompt"| F["PromptTemplates.buildPaperPrompt"]
    F -->|"Return Content"| E
    E -->|"Return PaperResponseDto"| D
    D -->|"Validate Response"| C
    C -->|"Save AcademicPaper & Questions"| G[("MySQL / H2 Database")]
    C -->|"Render Response"| H["paper-preview.html"]
```

---

## 3. Discovered Root Causes

1. **Semantic Conceptual Confusion (Exam Questions vs. Scholarly Paper):**
   - The engine was originally constructed as an *examination paper generator* that produced lists of MCQs, Short Answer, and Coding problems, rather than a *scholarly research paper* containing Abstract, Keywords, Introduction, Main Body Sections, Discussion, Conclusion, and Citations.
2. **AI Prompt Specification Mismatch:**
   - In `PromptTemplates.buildPaperPrompt`, the instruction prompt requested "academic practice paper" questions with section tags like `SECTION A — MCQ`, completely omitting academic structural sections (Abstract, Introduction, Theoretical Analysis, Discussion, and Conclusion).
3. **Missing Persistence & Schema Attributes:**
   - `AcademicPaper.java` and `PaperResponseDto.java` lacked dedicated fields for `abstractText`, `keywords`, `introduction`, `sectionsJson`, `discussion`, `conclusion`, `language`, `wordCount`, and `validationStatus`.
4. **Lack of Strict Difficulty Calibration:**
   - Difficulty was previously used solely to modulate question templates rather than controlling the depth, mathematical rigor, and microarchitectural analysis of scholarly prose.
5. **Absence of Output Verification:**
   - Output lacked validation guards to detect and reject empty sections, duplicate headings, repetitive text, or missing topics before persisting to the database.
