package com.placement.dsa.ai;

import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.entity.DailyProblem;

public class PromptTemplates {

    public static String buildPaperPrompt(PaperGenerationDto dto) {
        return """
            You are an expert academic research paper author and computer science educator.

            Generate a comprehensive, publication-grade structured academic research paper and evaluation module using the following parameters:
            Topic: %s
            Subject: %s
            Academic Level: %s
            Difficulty: %s
            Language: %s
            Paper Type: %s
            Citation Style: %s
            Question Count: %d
            Total Marks: %d
            Duration: %d minutes

            CRITICAL REQUIREMENTS:
            1. The output MUST be an authentic College/University Examination Question Paper, NOT a research article.
            2. EXPLICITLY PROHIBITED CONTENT:
               - DO NOT generate an Abstract.
               - DO NOT generate a Literature Review.
               - DO NOT generate Research Methodology or Findings.
               - DO NOT generate Research Discussion or Academic Conclusion.
               - DO NOT generate Bibliographies or Citations.
               The final paper must strictly consist of examination questions with marks and clear sections.
            3. Structure:
               - Title: Professional examination title (e.g., "%s Examination Paper").
               - General Instructions: Formal university examination instructions (4 items).
               - Sections:
                 * Section A: Multiple Choice Questions (1 or 2 Marks each)
                 * Section B: Conceptual & Short Answer Questions (5 Marks each)
                 * Section C: Problem-Solving, Long Answer & Coding Questions (10 Marks each)
               - Exactly %d questions matching %s difficulty on topic "%s".
            4. Topic Relevance:
               - Every question MUST directly test the chosen topic "%s" under subject "%s".
               - Do not include unrelated topics.
            5. Language: Generate questions and instructions in %s.

            Return ONLY valid JSON matching this exact schema:
            {
              "title": "%s Examination Paper",
              "subject": "%s",
              "topic": "%s",
              "academicLevel": "%s",
              "difficulty": "%s",
              "language": "%s",
              "durationMinutes": %d,
              "totalMarks": %d,
              "instructions": "1. Answer all questions as instructed.\\n2. Figures to the right indicate full marks.\\n3. State explicit time and space complexity where applicable.",
              "questions": [
                {
                  "questionNumber": 1,
                  "sectionName": "SECTION A — MULTIPLE CHOICE QUESTIONS",
                  "questionText": "...",
                  "questionType": "MCQ",
                  "marks": 2,
                  "difficulty": "%s",
                  "options": ["A. ...", "B. ...", "C. ...", "D. ..."],
                  "correctAnswer": "Option A",
                  "explanation": "..."
                }
              ],
              "citations": ["..."]
            }
            Ensure all content is unique, rigorous, and strictly free of duplicate or repetitive paragraphs.
            """.formatted(
                dto.getTopic(),
                dto.getSubject(),
                dto.getAcademicLevel(),
                dto.getDifficulty(),
                dto.getLanguage() != null ? dto.getLanguage() : "English",
                dto.getPaperType(),
                dto.getCitationStyle(),
                dto.getQuestionCount() != null ? dto.getQuestionCount() : 10,
                dto.getTotalMarks() != null ? dto.getTotalMarks() : 50,
                dto.getDurationMinutes() != null ? dto.getDurationMinutes() : 60,
                dto.getCitationStyle(),
                dto.getQuestionCount() != null ? dto.getQuestionCount() : 10,
                dto.getDifficulty(),
                dto.getLanguage() != null ? dto.getLanguage() : "English",
                dto.getSubject(),
                dto.getTopic(),
                dto.getAcademicLevel(),
                dto.getDifficulty(),
                dto.getLanguage() != null ? dto.getLanguage() : "English",
                dto.getDurationMinutes() != null ? dto.getDurationMinutes() : 60,
                dto.getTotalMarks() != null ? dto.getTotalMarks() : 50,
                dto.getDifficulty()
        );
    }

    public static String buildHintPrompt(DailyProblem problem, int level) {
        String levelName = switch (level) {
            case 1 -> "Understand the Problem (Explain what the problem asks in simple terms without algorithms)";
            case 2 -> "Think About the Approach (Give key mathematical or logical observations)";
            case 3 -> "Choose a Data Structure (Suggest the optimal data structures and why they fit)";
            case 4 -> "Improve Your Approach (Detail algorithmic logic, two-pointers, hashing, DP transitions)";
            case 5 -> "Pseudocode (Step-by-step pseudo-code without directly writing raw Java/Python source)";
            default -> "Guidance";
        };

        return """
            Provide progressive DSA hint level %d: %s.
            Problem: %s
            Difficulty: %s
            Topic: %s
            Description: %s

            Rule: Do NOT reveal the full copy-paste final code. Guide the student to discover it.
            """.formatted(level, levelName, problem.getTitle(), problem.getDifficulty(), problem.getTopic(), problem.getDescription());
    }

    public static String buildCodeReviewPrompt(DailyProblem problem, String code, String language) {
        return """
            Perform an insightful AI Code Review for a student DSA solution.
            Problem: %s
            Expected Time Complexity: %s
            Expected Space Complexity: %s
            Language: %s
            Student Code:
            ```
            %s
            ```

            Return structured evaluation containing:
            1. Correctness status
            2. Time Complexity analysis
            3. Space Complexity analysis
            4. Optimization suggestions
            5. Alternative clean approach
            6. Code quality notes
            """.formatted(
                problem.getTitle(),
                problem.getExpectedTimeComplexity() != null ? problem.getExpectedTimeComplexity() : "O(n)",
                problem.getExpectedSpaceComplexity() != null ? problem.getExpectedSpaceComplexity() : "O(1)",
                language,
                code
        );
    }
}
