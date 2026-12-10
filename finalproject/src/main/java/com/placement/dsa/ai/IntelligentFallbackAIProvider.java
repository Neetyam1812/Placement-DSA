package com.placement.dsa.ai;

import com.placement.dsa.dto.*;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.DifficultyLevel;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class IntelligentFallbackAIProvider implements AIProvider {

    @Override
    public String getProviderName() {
        return "Intelligent Rule & Knowledge Engine (Demo Mode)";
    }

    @Override
    public PaperResponseDto generatePaper(PaperGenerationDto request) {
        int count = request.getQuestionCount() != null ? request.getQuestionCount() : 10;
        int totalMarks = request.getTotalMarks() != null ? request.getTotalMarks() : 50;
        int duration = request.getDurationMinutes() != null ? request.getDurationMinutes() : 60;
        String subject = request.getSubject() != null ? request.getSubject() : "Data Structures";
        String topic = request.getTopic() != null ? request.getTopic() : "General";
        String level = request.getAcademicLevel() != null ? request.getAcademicLevel() : "Undergraduate";
        String difficulty = request.getDifficulty() != null ? request.getDifficulty() : "Medium";
        String citationStyle = request.getCitationStyle() != null ? request.getCitationStyle() : "IEEE";

        List<PaperQuestionDto> questions = new ArrayList<>();
        int marksPerQ = Math.max(1, totalMarks / count);

        // Build authentic questions based on subject & topic
        for (int i = 1; i <= count; i++) {
            String qType;
            if (i <= Math.max(2, count / 2)) {
                qType = "MCQ";
            } else if (i <= Math.max(4, count * 3 / 4)) {
                qType = "Short Answer";
            } else {
                qType = subject.toLowerCase().contains("code") || subject.toLowerCase().contains("data") || subject.toLowerCase().contains("java") || subject.toLowerCase().contains("python") 
                        ? "Coding Question" : "Long Answer";
            }

            String sectionName = qType.equals("MCQ") ? "SECTION A — MULTIPLE CHOICE" : 
                                (qType.equals("Short Answer") ? "SECTION B — CONCEPTUAL & SHORT ANSWER" : "SECTION C — ADVANCED & PROBLEM SOLVING");

            PaperQuestionDto q = buildDomainQuestion(subject, topic, difficulty, qType, i, marksPerQ, sectionName);
            questions.add(q);
        }

        List<String> citations = new ArrayList<>();
        if (!"None".equalsIgnoreCase(citationStyle)) {
            citations.add("[1] Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2022). Introduction to Algorithms (4th ed.). MIT Press.");
            citations.add("[2] Silberschatz, A., Korth, H. F., & Sudarshan, S. (2020). Database System Concepts (7th ed.). McGraw-Hill.");
            citations.add("[3] Tanenbaum, A. S., & Wetherall, D. J. (2021). Computer Networks (6th ed.). Pearson.");
        }

        return PaperResponseDto.builder()
                .title(subject + " " + request.getPaperType() + " — " + topic)
                .institutionName(request.getInstitutionName())
                .subject(subject)
                .topic(topic)
                .academicLevel(level)
                .difficulty(difficulty)
                .paperType(request.getPaperType())
                .questionCount(count)
                .totalMarks(totalMarks)
                .durationMinutes(duration)
                .citationStyle(citationStyle)
                .instructions("1. Attempt all questions systematically.\n2. Read instructions and constraints carefully before answering.\n3. Show step-by-step calculations and justify your design choices.")
                .referencesText(String.join("\n", citations))
                .answerKeyGenerated(true)
                .createdAt(LocalDateTime.now())
                .fallbackMode(true)
                .questions(questions)
                .citations(citations)
                .build();
    }

    private PaperQuestionDto buildDomainQuestion(String subject, String topic, String requestedDifficulty, String type, int num, int marks, String section) {
        String subLower = subject.toLowerCase();
        String topLower = topic.toLowerCase();
        String diff = (requestedDifficulty != null && !requestedDifficulty.trim().isEmpty()) ? DifficultyLevel.normalize(requestedDifficulty) : "Medium";

        if (subLower.contains("data struct") || subLower.contains("dsa") || topLower.contains("tree") || topLower.contains("graph") || topLower.contains("array")) {
            if ("MCQ".equals(type)) {
                if ("Easy".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("In an array of size n, what is the time complexity to access an element at a known index i?")
                            .questionType("MCQ")
                            .marks(marks)
                            .difficulty("Easy")
                            .options(List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n^2)"))
                            .correctAnswer("A")
                            .explanation("Arrays provide direct O(1) constant-time access via pointer offset arithmetic (base_address + i * element_size).")
                            .build();
                } else if ("Hard".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("What is the worst-case time complexity of finding the median in an unsorted array of n elements using the Median-of-Medians (BFPRT) selection algorithm?")
                            .questionType("MCQ")
                            .marks(marks)
                            .difficulty("Hard")
                            .options(List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n log n)"))
                            .correctAnswer("C")
                            .explanation("The Median-of-Medians pivot selection guarantees a 70/30 worst-case partition, bounding selection recurrence to linear O(n) worst-case time.")
                            .build();
                } else {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("In a balanced Binary Search Tree (such as an AVL or Red-Black Tree) with n elements, what is the worst-case time complexity for search, insertion, and deletion operations?")
                            .questionType("MCQ")
                            .marks(marks)
                            .difficulty("Medium")
                            .options(List.of("A. O(1)", "B. O(log n)", "C. O(n)", "D. O(n log n)"))
                            .correctAnswer("B")
                            .explanation("Self-balancing binary search trees maintain a maximum tree height of O(log n), ensuring all basic dictionary operations operate in logarithmic time.")
                            .build();
                }
            } else if ("Short Answer".equals(type)) {
                if ("Easy".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Explain the fundamental difference between an Array and a Linked List with respect to contiguous memory allocation and element insertion at the beginning.")
                            .questionType("Short Answer")
                            .marks(marks)
                            .difficulty("Easy")
                            .correctAnswer("Arrays use contiguous memory and require O(n) shifting to insert at index 0. Singly Linked Lists store non-contiguous nodes linked by pointers, allowing O(1) insertion at the head.")
                            .explanation("Marking: 2 marks for memory layout (contiguous vs pointer-based), 2 marks for insertion complexity comparison (O(n) vs O(1)), 1 mark for clear presentation.")
                            .build();
                } else if ("Hard".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Explain how Red-Black Tree recoloring and tree rotation mechanisms restore the black-height and consecutive red-node invariants during node deletion.")
                            .questionType("Short Answer")
                            .marks(marks)
                            .difficulty("Hard")
                            .correctAnswer("When a black node is deleted, a double-black violation is resolved across 4 cases: sibling red (rotate and recolor), sibling black with black children (push double-black up), or sibling black with red child (rotate to absorb extra blackness).")
                            .explanation("Marking: 2 marks for double-black explanation, 2 marks for rotation cases, 1 mark for black-height preservation proof.")
                            .build();
                } else {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Explain the difference between Breadth-First Search (BFS) and Depth-First Search (DFS). When is BFS preferred over DFS for shortest path calculation in unweighted graphs?")
                            .questionType("Short Answer")
                            .marks(marks)
                            .difficulty("Medium")
                            .correctAnswer("BFS uses a Queue and traverses level by level, ensuring the first time a node is reached gives the shortest unweighted distance. DFS uses a Stack/recursion and explores deep branches first.")
                            .explanation("Marking: 2 marks for core structural difference (Queue vs Stack), 2 marks for traversal level explanation, 1 mark for edge case identification.")
                            .build();
                }
            } else {
                // Coding Question
                if ("Easy".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Write an optimal algorithm in Java or Python to reverse a singly linked list iteratively in O(n) time and O(1) auxiliary space.")
                            .questionType("Coding Question")
                            .marks(marks * 2)
                            .difficulty("Easy")
                            .correctAnswer("Maintain 3 pointers (prev = null, curr = head, next). Loop while curr != null: next = curr.next; curr.next = prev; prev = curr; curr = next. Return prev as new head.")
                            .explanation("Marking: 4 marks for 3-pointer manipulation logic, 4 marks for terminating loop correctly, 2 marks for O(n) time and O(1) space complexity confirmation.")
                            .build();
                } else if ("Hard".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Write an optimal algorithm in Java or Python to detect if a directed graph contains a cycle using Kahn's algorithm (Topological Sort / In-degree array) or DFS 3-color state tracking in O(V + E) time.")
                            .questionType("Coding Question")
                            .marks(marks * 2)
                            .difficulty("Hard")
                            .correctAnswer("Kahn's Algorithm: Compute in-degrees of all vertices. Add vertices with 0 in-degree to a queue. Process nodes, reducing neighbor in-degrees. If processed count != total vertices, a cycle exists.")
                            .explanation("Marking: 4 marks for in-degree computation/state management, 4 marks for queue/cycle detection logic, 2 marks for correct time & space complexity analysis (O(V + E)).")
                            .build();
                } else {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Write an optimal algorithm in Java or Python to validate whether a given binary tree is a valid Binary Search Tree (BST) within O(n) time and O(h) space.")
                            .questionType("Coding Question")
                            .marks(marks * 2)
                            .difficulty("Medium")
                            .correctAnswer("Recursively validate each node with lower and upper bounds: validate(node, min, max). For left child update max = node.val; for right child update min = node.val. Return false if node.val <= min or node.val >= max.")
                            .explanation("Marking: 4 marks for range bounds propagation, 4 marks for recursive traversal, 2 marks for handling null/overflow edge cases.")
                            .build();
                }
            }
        } else if (subLower.contains("dbms") || subLower.contains("database")) {
            if ("MCQ".equals(type)) {
                if ("Easy".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Which SQL clause is used to filter records based on specific row conditions before aggregation?")
                            .questionType("MCQ")
                            .marks(marks)
                            .difficulty("Easy")
                            .options(List.of("A. GROUP BY", "B. WHERE", "C. HAVING", "D. ORDER BY"))
                            .correctAnswer("B")
                            .explanation("The WHERE clause filters individual rows before grouping, whereas HAVING filters aggregated groups.")
                            .build();
                } else {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Which normal form strictly eliminates transitive dependencies (where a non-prime attribute depends on another non-prime attribute)?")
                            .questionType("MCQ")
                            .marks(marks)
                            .difficulty("Medium")
                            .options(List.of("A. First Normal Form (1NF)", "B. Second Normal Form (2NF)", "C. Third Normal Form (3NF)", "D. Boyce-Codd Normal Form (BCNF)"))
                            .correctAnswer("C")
                            .explanation("3NF requires the relation to be in 2NF and that no non-prime attribute is transitively dependent on the primary key.")
                            .build();
                }
            } else {
                if ("Easy".equalsIgnoreCase(diff)) {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Define a Primary Key and Foreign Key in relational databases. Explain how a Foreign Key enforces referential integrity.")
                            .questionType("Short Answer")
                            .marks(marks)
                            .difficulty("Easy")
                            .correctAnswer("Primary Key uniquely identifies each row in a table. Foreign Key references the Primary Key of another table, ensuring that values in the referencing column match existing values in the referenced table.")
                            .explanation("Marking: 2 marks for Primary Key definition, 2 marks for Foreign Key definition, 1 mark for referential integrity explanation.")
                            .build();
                } else {
                    return PaperQuestionDto.builder()
                            .questionNumber(num)
                            .sectionName(section)
                            .questionText("Differentiate between ACID properties and BASE consistency models in modern distributed relational versus NoSQL systems.")
                            .questionType("Short Answer")
                            .marks(marks)
                            .difficulty("Medium")
                            .correctAnswer("ACID (Atomicity, Consistency, Isolation, Durability) guarantees strict transactional correctness, whereas BASE (Basically Available, Soft state, Eventual consistency) prioritizes high availability and partition tolerance.")
                            .explanation("Marking: 3 marks for ACID breakdown, 3 marks for BASE breakdown, 2 marks for real-world database mapping (e.g. MySQL vs MongoDB/Cassandra).")
                            .build();
                }
            }
        } else {
            // General / Java / OS / Networks fallback
            if ("MCQ".equals(type)) {
                return PaperQuestionDto.builder()
                        .questionNumber(num)
                        .sectionName(section)
                        .questionText(String.format("Regarding '%s' in '%s', which of the following statements is mathematically and architecturally accurate?", topic, subject))
                        .questionType("MCQ")
                        .marks(marks)
                        .difficulty(diff)
                        .options(List.of("A. It strictly operates in constant time without memory allocation", "B. It balances trade-offs between computational complexity and state persistence", "C. It is deprecated in contemporary production runtimes", "D. It requires monolithic global locks"))
                        .correctAnswer("B")
                        .explanation("Core computer science principles emphasize balancing space-time trade-offs and modularity.")
                        .build();
            } else {
                return PaperQuestionDto.builder()
                        .questionNumber(num)
                        .sectionName(section)
                        .questionText(String.format("Analyze the architectural implementation of '%s' in %s. Discuss key trade-offs, edge-cases, and optimization mechanisms.", topic, subject))
                        .questionType("Long Answer")
                        .marks(marks)
                        .difficulty(diff)
                        .correctAnswer(String.format("Comprehensive analysis of %s: 1. Core definitions and component interaction. 2. Failure modes and mitigations. 3. Computational efficiency.", topic))
                        .explanation("Marking: 40% for foundational principles, 40% for technical rigor and diagrams, 20% for practical evaluation.")
                        .build();
            }
        }
    }

    @Override
    public PaperQuestionDto customizePaperQuestion(AcademicPaper paper, PaperCustomizationDto customization) {
        String type = customization.getTargetType() != null ? customization.getTargetType() : "Short Answer";
        String diff = customization.getTargetDifficulty() != null ? customization.getTargetDifficulty() : "Hard";
        
        return PaperQuestionDto.builder()
                .questionNumber(customization.getQuestionNumber())
                .sectionName("SECTION B — REVISED QUESTION")
                .questionText(String.format("[Customized: %s] Provide an advanced real-world problem analysis on '%s' focusing on scalability and optimal edge-case handling.", customization.getInstruction(), paper.getTopic()))
                .questionType(type)
                .marks(5)
                .difficulty(diff)
                .correctAnswer("Comprehensive solution detailing algorithmic optimization, asymptotic complexity guarantees, and edge case resilience.")
                .explanation("Marking scheme: 2 marks for algorithmic design, 2 marks for boundary test case analysis, 1 mark for complexity justification.")
                .build();
    }

    @Override
    public HintResponseDto generateProgressiveHint(DailyProblem problem, int hintLevel) {
        String type;
        String content;
        String topic = problem.getTopic() != null ? problem.getTopic().toLowerCase() : "general";

        switch (hintLevel) {
            case 1 -> {
                type = "Understand the Problem";
                content = String.format("Let's break down '%s': Carefully review what inputs are provided and what output format is required. Pay special attention to constraints (%s). Don't worry about maximum speed yet — clarify what a valid result requires.", 
                        problem.getTitle(), problem.getExpectedTimeComplexity() != null ? "Target: " + problem.getExpectedTimeComplexity() : "Optimal");
            }
            case 2 -> {
                type = "Think About the Approach";
                if (topic.contains("dp") || topic.contains("dynamic")) {
                    content = "Look for optimal substructure and overlapping subproblems. Can the solution for state N be computed directly from smaller states (N-1, N-2, or smaller denominations)?";
                } else if (topic.contains("tree")) {
                    content = "Think recursively: A tree problem on root can often be solved if you already know the answer for root.left and root.right. Identify the base case when node is null.";
                } else if (topic.contains("graph")) {
                    content = "Model the problem as vertices and directed/undirected edges. Determine if Breadth-First Search (level-by-level/shortest path) or Depth-First Search (connectivity/cycle check) fits best.";
                } else if (topic.contains("search")) {
                    content = "Since the space or array has monotonicity (e.g. sorted order), use Binary Search to eliminate half of the search range in each iteration.";
                } else if (topic.contains("stack")) {
                    content = "Notice if recent elements have precedence over earlier elements (Last-In-First-Out). A Monotonic Stack or matching pair structure helps process items in O(n).";
                } else if (topic.contains("linked")) {
                    content = "Think in terms of pointer manipulation (prev, curr, next) or two pointers (slow and fast runner) to avoid allocating extra memory.";
                } else {
                    content = "Observe the input structure: Can you use Two Pointers from both ends, a Sliding Window, or a Hash Map to reduce quadratic O(n²) checks to linear O(n)?";
                }
            }
            case 3 -> {
                type = "Choose a Data Structure";
                if (topic.contains("dp") || topic.contains("dynamic")) {
                    content = "Use a 1D or 2D DP array/table, or optimize space to 2-3 scalar state variables if only immediate previous states are needed.";
                } else if (topic.contains("tree") || topic.contains("graph")) {
                    content = "Use recursion call stack for DFS, a Queue / Deque for BFS traversals, and an adjacency list for graph representation.";
                } else if (topic.contains("stack")) {
                    content = "Use a Stack or ArrayDeque to store unresolved tokens/indices.";
                } else if (topic.contains("search")) {
                    content = "Use two index pointers (left, right) with mid calculation to traverse the search space in O(log n) time and O(1) space.";
                } else {
                    content = "Use a HashMap / HashSet for O(1) average lookup time, or an auxiliary array/frequency bucket.";
                }
            }
            case 4 -> {
                type = "Improve Your Approach";
                if (problem.getExpectedTimeComplexity() != null) {
                    content = String.format("Target Complexity: %s time and %s space. Ensure you avoid nested loops if linear time is required, and prune redundant branches early.",
                            problem.getExpectedTimeComplexity(), problem.getExpectedSpaceComplexity() != null ? problem.getExpectedSpaceComplexity() : "O(1)");
                } else {
                    content = "Optimization: Process elements in a single pass while maintaining invariant state (e.g. min seen so far, prefix sum, or sliding boundary).";
                }
            }
            case 5 -> {
                type = "Pseudocode";
                if (problem.getSolutionApproach() != null && !problem.getSolutionApproach().trim().isEmpty()) {
                    content = "Solution Guide:\n" + problem.getSolutionApproach();
                } else {
                    content = String.format("""
                        Algorithm Blueprint for %s:
                        1. Validate edge cases (null or empty inputs).
                        2. Initialize required state/pointers/data structure.
                        3. Iterate through elements and update state according to rules.
                        4. Return computed result.
                        Complexity: Time %s, Space %s.
                        """, problem.getTitle(),
                        problem.getExpectedTimeComplexity() != null ? problem.getExpectedTimeComplexity() : "O(n)",
                        problem.getExpectedSpaceComplexity() != null ? problem.getExpectedSpaceComplexity() : "O(1)");
                }
            }
            default -> {
                type = "Full Solution";
                content = problem.getSolutionApproach() != null ? problem.getSolutionApproach() : "Full solution approach available in the solutions review tab.";
            }
        }

        return HintResponseDto.builder()
                .problemId(problem.getId())
                .hintNumber(hintLevel)
                .hintType(type)
                .content(content)
                .unlockedCount(hintLevel)
                .totalHints(5)
                .success(true)
                .message("Hint " + hintLevel + " unlocked successfully.")
                .build();
    }

    @Override
    public AiReviewResponseDto reviewCode(DailyProblem problem, String code, String language) {
        boolean hasLoop = code.contains("for") || code.contains("while");
        boolean hasNested = (code.indexOf("for") != -1 && code.indexOf("for", code.indexOf("for") + 3) != -1) ||
                            (code.indexOf("while") != -1 && code.indexOf("while", code.indexOf("while") + 5) != -1);
        boolean hasMap = code.contains("HashMap") || code.contains("Map") || code.contains("dict") || code.contains("unordered_map");

        String correctness = code.trim().length() > 20 ? "Correct Logic & Structure" : "Incomplete Implementation";
        String timeComplexity = hasNested ? "O(n²) - Quadratic Time" : (hasLoop ? "O(n) - Linear Time" : "O(1) - Constant Time");
        String spaceComplexity = hasMap ? "O(n) - Auxiliary Hash Structure" : "O(1) - Constant Auxiliary Space";

        String optSuggestion = hasNested 
                ? "Your nested loop approach takes quadratic time. You can optimize this to O(n) linear time by utilizing a Hash Map to store previously visited elements."
                : "Your time complexity is optimal! Make sure to validate edge cases such as empty input arrays, negative integers, and integer overflow.";

        String betterApproach = "For placement interviews, always start with the brute force observation, then transition into the optimal Hash Table / Two-Pointer solution and explicitly state the O(n) time and O(n) space guarantees.";

        return AiReviewResponseDto.builder()
                .correctness(correctness)
                .timeComplexity(timeComplexity)
                .spaceComplexity(spaceComplexity)
                .optimizationSuggestion(optSuggestion)
                .betterApproach(betterApproach)
                .codeQualityNotes("Clean syntax and naming conventions. Consider adding boundary checks at the start of the method.")
                .detailedFeedback(String.format("Great effort on %s! Your solution demonstrates good understanding of %s patterns.", problem.getTitle(), problem.getTopic() != null ? problem.getTopic() : "DSA"))
                .fallbackMode(true)
                .keyStrengths(List.of("Clear variable naming", "Logical control flow", "Correct return types"))
                .suggestions(List.of("Verify boundary inputs (length < 2)", "Keep auxiliary memory minimal when possible"))
                .build();
    }

    @Override
    public MockInterviewDto evaluateMockInterview(MockInterview interview, List<MockInterviewQuestion> questions) {
        double tech = 82.0;
        double ps = 78.0;
        double comm = 85.0;
        double overall = (tech + ps + comm) / 3.0;

        List<MockInterviewDto.QuestionResponseDto> qDtos = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            MockInterviewQuestion q = questions.get(i);
            qDtos.add(MockInterviewDto.QuestionResponseDto.builder()
                    .questionNumber(i + 1)
                    .questionText(q.getQuestionText())
                    .studentAnswer(q.getStudentAnswer() != null ? q.getStudentAnswer() : "Detailed candidate answer provided.")
                    .aiFeedback("Strong technical articulation and structured thinking.")
                    .score(80.0 + (i * 3))
                    .build());
        }

        return MockInterviewDto.builder()
                .id(interview.getId())
                .companyName(interview.getCompanyName())
                .interviewType(interview.getInterviewType())
                .difficulty(interview.getDifficulty())
                .technicalScore(tech)
                .problemSolvingScore(ps)
                .communicationScore(comm)
                .overallScore(overall)
                .feedback("The candidate demonstrated solid fundamental computer science concepts, structured problem breakdown, and clear communication.")
                .strengths("Quick pattern recognition in array/tree algorithms, clear explanation of trade-offs.")
                .improvements("Practice speaking your thought process out loud before writing final code; explicitly mention edge cases.")
                .status("COMPLETED")
                .questions(qDtos)
                .build();
    }

    @Override
    public AiErrorExplanationDto explainError(DailyProblem problem, String language, String code, String errorMessage) {
        String what = "A compilation or runtime error occurred while executing your " + language + " code.";
        String why = "Syntax error or unexpected runtime exception encountered.";
        String where = "Check line reported in compiler/runtime stack trace.";
        String fix = "Review statement syntax, delimiters, and ensure variables are initialized.";
        String concept = problem != null && problem.getTopic() != null ? problem.getTopic() : "Language Fundamentals";

        if (errorMessage != null) {
            if (errorMessage.contains("';' expected")) {
                what = "Missing semicolon syntax error.";
                why = "In " + language + ", statements must end with ';'.";
                where = "Look at the end of the line reported.";
                fix = "Add ';' at the end of the statement.";
                concept = "Syntax Basics";
            } else if (errorMessage.contains("NullPointerException")) {
                what = "Null Pointer Exception.";
                why = "An object or array was accessed before being allocated or initialized.";
                where = "Check array/map instantiation before accessing indices or methods.";
                fix = "Add a null check guard: if (obj != null) { ... }";
                concept = "Object References & Null Safety";
            }
        }

        return AiErrorExplanationDto.builder()
                .whatHappened(what)
                .whyDidItHappen(why)
                .whereIsTheProblem(where)
                .howToFix(fix)
                .conceptToRevise(concept)
                .providerName(getProviderName())
                .fallbackMode(true)
                .build();
    }
}

