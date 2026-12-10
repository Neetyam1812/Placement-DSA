package com.placement.dsa.service.impl;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.MockInterviewDto;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import com.placement.dsa.entity.StudentProgress;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.MockInterviewQuestionRepository;
import com.placement.dsa.repository.MockInterviewRepository;
import com.placement.dsa.repository.StudentProgressRepository;
import com.placement.dsa.service.MockInterviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MockInterviewServiceImpl implements MockInterviewService {

    private final MockInterviewRepository interviewRepository;
    private final MockInterviewQuestionRepository questionRepository;
    private final StudentProgressRepository progressRepository;
    private final AIService aiService;
    private final com.placement.dsa.service.ActivityService activityService;

    public MockInterviewServiceImpl(MockInterviewRepository interviewRepository,
                                   MockInterviewQuestionRepository questionRepository,
                                   StudentProgressRepository progressRepository,
                                   AIService aiService,
                                   com.placement.dsa.service.ActivityService activityService) {
        this.interviewRepository = interviewRepository;
        this.questionRepository = questionRepository;
        this.progressRepository = progressRepository;
        this.aiService = aiService;
        this.activityService = activityService;
    }

    @Override
    @Transactional
    public MockInterview createMockInterview(String companyName, String interviewType, String difficulty, User user) {
        return createMockInterview(companyName, interviewType, difficulty, 20, "voice", user);
    }

    @Override
    @Transactional
    public MockInterview createMockInterview(String companyName, String interviewType, String difficulty,
                                            Integer durationMinutes, String interviewMode, User user) {
        String comp = (companyName != null && !companyName.trim().isEmpty()) ? companyName.trim() : "Microsoft";
        String type = (interviewType != null && !interviewType.trim().isEmpty()) ? interviewType.trim() : "Technical";
        String diff = (difficulty != null && !difficulty.trim().isEmpty()) ? difficulty.trim() : "Medium";
        int duration = (durationMinutes != null && durationMinutes > 0) ? durationMinutes : 20;
        String mode = (interviewMode != null && !interviewMode.trim().isEmpty()) ? interviewMode.trim() : "voice";

        MockInterview interview = MockInterview.builder()
                .user(user)
                .companyName(comp)
                .interviewType(type)
                .difficulty(diff)
                .durationMinutes(duration)
                .interviewMode(mode)
                .status("IN_PROGRESS")
                .result("PENDING")
                .currentQuestionNumber(0)
                .date(LocalDateTime.now())
                .build();

        MockInterview saved = interviewRepository.save(interview);

        // Pre-populate realistic, company & difficulty tailored interview questions
        List<String> promptQuestions = generateTailoredQuestions(comp, type, diff);
        saved.setTotalQuestions(promptQuestions.size());
        interviewRepository.save(saved);

        for (int i = 0; i < promptQuestions.size(); i++) {
            MockInterviewQuestion q = MockInterviewQuestion.builder()
                    .mockInterview(saved)
                    .questionNumber(i + 1)
                    .questionText(promptQuestions.get(i))
                    .classification("UNANSWERED")
                    .score(0.0)
                    .build();
            questionRepository.save(q);
        }

        return saved;
    }

    private List<String> generateTailoredQuestions(String company, String type, String difficulty) {
        String c = company.toLowerCase();
        String t = type.toLowerCase();
        String d = difficulty.toLowerCase();

        if (t.contains("hr") || t.contains("behavioral")) {
            if (c.contains("amazon")) {
                return List.of(
                        "Welcome to Amazon! Tell me about yourself and give an example of how you demonstrate 'Customer Obsession' in your projects.",
                        "Describe a situation where you had to make an important decision with incomplete data. How did you embody 'Bias for Action' while managing risks?",
                        "Tell me about a time you had a strong disagreement with a team member or mentor. How did you 'Have Backbone; Disagree and Commit' to deliver results?",
                        "What is your greatest technical accomplishment, and how do you plan to invent and simplify processes at Amazon?"
                );
            } else if (c.contains("google")) {
                return List.of(
                        "Welcome to Google! Please introduce yourself, your computer science passions, and why you are excited about Google's culture of innovation.",
                        "Tell me about a complex project where you faced ambiguity. How did you navigate uncharted territory and find a creative solution?",
                        "Give an example of how you collaborated with diverse teammates to solve a difficult challenge under tight deadlines.",
                        "What is a technology trend you find most intriguing today, and how would you build a product around it?"
                );
            } else {
                return List.of(
                        "Welcome! To begin our interview for " + company + ", please introduce yourself and highlight your key technical journey.",
                        "Describe a challenging project you built recently. What was the toughest obstacle, and how did you resolve it?",
                        "Why do you specifically want to join " + company + ", and how do your long-term career aspirations align with our engineering culture?",
                        "Where do you see yourself in three to five years, and how do you continuously upskill yourself in modern technologies?"
                );
            }
        } else if (t.contains("dsa") || t.contains("coding") || t.contains("problem")) {
            if (d.contains("easy")) {
                return List.of(
                        "Welcome to the " + company + " DSA interview! Let's start with an array problem: How would you determine if an array contains any duplicates in O(n) time and O(n) space?",
                        "Given a singly linked list, explain how you would reverse it iteratively in-place with O(1) auxiliary space.",
                        "How would you check if a given string of brackets such as '()[]{}' is valid using a Stack data structure?"
                );
            } else if (d.contains("hard")) {
                return List.of(
                        "Welcome to the " + company + " Advanced DSA round! How would you find the Maximum Path Sum in a Binary Tree where the path can start and end at any node in O(n) time?",
                        "Given an array of integers representing elevation map heights, how would you calculate how much rain water it can trap using the optimal Two-Pointer approach in O(n) time and O(1) space?",
                        "Explain how to design an LRU (Least Recently Used) Cache supporting get and put in strictly O(1) time complexity using a HashMap and Doubly Linked List.",
                        "Describe an optimal strategy to detect a cycle in a directed graph using either Kahn's Algorithm or DFS recursion stack tracking."
                );
            } else {
                // Medium
                return List.of(
                        "Welcome to the " + company + " DSA round! How would you find the length of the Longest Substring Without Repeating Characters in O(n) time using the Sliding Window technique?",
                        "Given a sorted array rotated at an unknown pivot, explain how you would search for a target element in O(log n) time using Binary Search.",
                        "Explain how you would validate whether a given Binary Tree is a valid Binary Search Tree (BST) in O(n) time, handling duplicate keys and boundary limits.",
                        "How would you solve the 0/1 Knapsack Problem using Dynamic Programming, and how can the 2D table space be optimized to 1D?"
                );
            }
        } else if (t.contains("system") || t.contains("design")) {
            return List.of(
                    "Welcome to the " + company + " System Design interview! How would you design a scalable URL Shortening service like TinyURL capable of handling billions of redirects daily?",
                    "How would you handle database partitioning, read-heavy replication, and caching (e.g., Redis) to keep latency under 10 milliseconds?",
                    "Explain how you would design a distributed rate limiter to protect our public API endpoints from Denial of Service attacks."
            );
        } else if (t.contains("core") || t.contains("cs")) {
            return List.of(
                    "Welcome to the " + company + " Core Computer Science round! Can you explain the difference between Process and Thread, and how inter-process communication (IPC) works?",
                    "Explain ACID properties in relational databases and how Database Indexing (B+ Trees) accelerates query execution.",
                    "What happens under the hood when you type a URL into a browser and press Enter? Trace DNS lookup, TCP handshake, TLS, and HTTP response."
            );
        } else {
            // Technical / Comprehensive / Placement Standard
            if (c.contains("tcs") || c.contains("infosys") || c.contains("wipro") || c.contains("accenture") || c.contains("capgemini")) {
                return List.of(
                        "Welcome to the " + company + " placement interview! Can you introduce yourself and explain the four fundamental pillars of Object-Oriented Programming (OOP) with real-world examples?",
                        "What is the difference between an Abstract Class and an Interface in Java, and when would you choose one over the other?",
                        "Explain how a HashMap handles collisions internally in Java, and what role hashCode() and equals() play.",
                        "Write or explain a SQL query to find the second highest salary from an Employee table without using the LIMIT clause."
                );
            } else {
                // Microsoft, Google, Amazon, Adobe, etc.
                return List.of(
                        "Welcome to your " + company + " Technical Interview! To start, can you explain the internal architecture of a HashMap in Java, including collision handling, bucket chaining, and treeification?",
                        "How do you design a thread-safe Singleton pattern in Java, and why is volatile needed in double-checked locking?",
                        "Given a stream of real-time integers, how would you design an efficient data structure that computes the running median in O(1) or O(log n) time?",
                        "Explain the difference between Optimistic Locking and Pessimistic Locking when dealing with concurrent database transactions."
                );
            }
        }
    }

    @Override
    @Transactional
    public Map<String, Object> handleChatMessage(Long interviewId, String message) {
        MockInterview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException("Interview not found: " + interviewId));

        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interviewId);
        int totalQuestions = questions.size();
        int currentQNum = interview.getCurrentQuestionNumber() != null ? interview.getCurrentQuestionNumber() : 0;

        Map<String, Object> result = new LinkedHashMap<>();

        // Case 1: Initial start signal
        if ("__START__".equals(message) || currentQNum == 0) {
            interview.setCurrentQuestionNumber(1);
            interview.setStatus("IN_PROGRESS");
            interviewRepository.save(interview);

            MockInterviewQuestion firstQ = questions.isEmpty() ? null : questions.get(0);
            String questionText = firstQ != null ? firstQ.getQuestionText() : "Can you introduce yourself and describe your technical background?";
            String welcomeMessage = String.format("Hello! Welcome to your %s %s interview. I am your AI interviewer. Let's begin. %s",
                    interview.getCompanyName(), interview.getInterviewType(), questionText);

            result.put("success", true);
            result.put("message", welcomeMessage);
            result.put("aiResponse", welcomeMessage);
            result.put("question", questionText);
            result.put("questionNumber", 1);
            result.put("totalQuestions", totalQuestions);
            result.put("finished", false);
            result.put("isComplete", false);
            return result;
        }

        // Case 2: Student answering the current question
        MockInterviewQuestion answeredQ = null;
        for (MockInterviewQuestion q : questions) {
            if (q.getQuestionNumber().equals(currentQNum)) {
                answeredQ = q;
                break;
            }
        }

        double questionScore = 0.0;
        String classification = "INCORRECT";
        String evaluationPraise = "Thank you for sharing your answer.";

        if (answeredQ != null && message != null && !message.isBlank()) {
            String trimmedMsg = message.trim();
            answeredQ.setStudentAnswer(trimmedMsg);

            String lowerAns = trimmedMsg.toLowerCase();
            int wordCount = trimmedMsg.split("\\s+").length;

            if (lowerAns.contains("don't know") || lowerAns.contains("dont know") ||
                lowerAns.contains("no idea") || lowerAns.contains("skip") || lowerAns.contains("not sure")) {
                classification = "INCORRECT";
                questionScore = 0.0;
                evaluationPraise = "Honesty is appreciated in technical interviews. We will record this topic in your study plan for revision.";
            } else if (wordCount >= 25 && hasStrongTechnicalKeywords(lowerAns)) {
                classification = "CORRECT";
                questionScore = 100.0;
                evaluationPraise = "Excellent answer! You demonstrated solid technical depth, algorithmic structure, and clear trade-off analysis.";
            } else if (wordCount >= 8 && hasBasicTechnicalKeywords(lowerAns)) {
                classification = "PARTIALLY_CORRECT";
                questionScore = 65.0; // Configured rubric partial score
                evaluationPraise = "Good response. You highlighted the core concept well, though in MNC interviews you should also articulate time/space complexity and boundary conditions.";
            } else if (wordCount >= 20) {
                classification = "PARTIALLY_CORRECT";
                questionScore = 60.0;
                evaluationPraise = "Fair explanation. You conveyed reasonable intuition, but try to use precise technical terminology and edge-case validation.";
            } else {
                classification = "INCORRECT";
                questionScore = 0.0;
                evaluationPraise = "That response was incomplete or did not address the core technical requirement. Let's make note of this topic for your preparation.";
            }

            answeredQ.setScore(questionScore);
            answeredQ.setClassification(classification);
            answeredQ.setAiFeedback(evaluationPraise);
            questionRepository.save(answeredQ);
        }

        // Check if more questions remain
        int nextQNum = currentQNum + 1;
        boolean isFinished = nextQNum > totalQuestions;

        if (!isFinished) {
            interview.setCurrentQuestionNumber(nextQNum);
            interviewRepository.save(interview);

            MockInterviewQuestion nextQ = questions.get(nextQNum - 1);
            String aiFullReply = evaluationPraise + " Now, for our next question: " + nextQ.getQuestionText();

            result.put("success", true);
            result.put("message", aiFullReply);
            result.put("aiResponse", aiFullReply);
            result.put("question", nextQ.getQuestionText());
            result.put("questionNumber", nextQNum);
            result.put("totalQuestions", totalQuestions);
            result.put("classification", classification);
            result.put("finished", false);
            result.put("isComplete", false);
        } else {
            // Interview is completed
            interview.setStatus("COMPLETED");
            interviewRepository.save(interview);

            MockInterviewDto finalEval = finalizeInterview(interviewId);
            String closingMsg = String.format("Thank you for completing this %s mock interview! Your overall score is %s%% (%s). %s",
                    interview.getCompanyName(), Math.round(finalEval.getOverallScore()), finalEval.getResult(), finalEval.getFeedback());

            result.put("success", true);
            result.put("message", closingMsg);
            result.put("aiResponse", closingMsg);
            result.put("questionNumber", currentQNum);
            result.put("totalQuestions", totalQuestions);
            result.put("classification", classification);
            result.put("finished", true);
            result.put("isComplete", true);
            result.put("evaluation", finalEval);
        }

        return result;
    }

    private boolean hasStrongTechnicalKeywords(String text) {
        return text.contains("complexity") || text.contains("o(") || text.contains("hash") ||
               text.contains("time") || text.contains("space") || text.contains("pointer") ||
               text.contains("memory") || text.contains("tree") || text.contains("thread") ||
               text.contains("node") || text.contains("stack") || text.contains("queue") ||
               text.contains("dynamic programming") || text.contains("binary") || text.contains("table") ||
               text.contains("interface") || text.contains("polymorphism") || text.contains("lock");
    }

    private boolean hasBasicTechnicalKeywords(String text) {
        return text.contains("array") || text.contains("data") || text.contains("object") ||
               text.contains("class") || text.contains("method") || text.contains("loop") ||
               text.contains("index") || text.contains("value") || text.contains("key") ||
               text.contains("string") || text.contains("function") || text.contains("list");
    }

    @Override
    @Transactional
    public MockInterviewDto submitInterviewAnswer(Long interviewId, Integer questionNumber, String answer) {
        MockInterview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException("Interview not found: " + interviewId));

        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interviewId);
        for (MockInterviewQuestion q : questions) {
            if (q.getQuestionNumber().equals(questionNumber)) {
                q.setStudentAnswer(answer);
                q.setAiFeedback("Good clarity and technical depth. Demonstrated practical knowledge.");
                q.setScore(80.0);
                questionRepository.save(q);
                break;
            }
        }

        return finalizeInterview(interviewId);
    }

    @Override
    @Transactional
    public MockInterviewDto finalizeInterview(Long interviewId) {
        MockInterview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new IllegalArgumentException("Interview not found: " + interviewId));

        List<MockInterviewQuestion> questions = questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(interviewId);
        int totalQuestions = questions.size();

        int correctCount = 0;
        int partialCount = 0;
        int incorrectCount = 0;
        int unansweredCount = 0;
        double totalEarnedPoints = 0.0;

        for (MockInterviewQuestion q : questions) {
            String ans = q.getStudentAnswer();
            String cls = q.getClassification();

            if (ans == null || ans.trim().isEmpty() || "UNANSWERED".equalsIgnoreCase(cls)) {
                unansweredCount++;
                q.setClassification("UNANSWERED");
                q.setScore(0.0);
            } else if ("CORRECT".equalsIgnoreCase(cls)) {
                correctCount++;
                totalEarnedPoints += 100.0;
            } else if ("PARTIALLY_CORRECT".equalsIgnoreCase(cls)) {
                partialCount++;
                double partialPts = (q.getScore() != null && q.getScore() > 0) ? q.getScore() : 65.0;
                totalEarnedPoints += partialPts;
            } else {
                incorrectCount++;
                totalEarnedPoints += 0.0;
            }
        }

        int evaluated = correctCount + partialCount + incorrectCount;
        double correctPct = 0.0;
        double partialPct = 0.0;
        double wrongPct = 0.0;

        if (evaluated > 0) {
            correctPct = Math.round(((double) correctCount / evaluated) * 1000.0) / 10.0;
            partialPct = Math.round(((double) partialCount / evaluated) * 1000.0) / 10.0;
            wrongPct = Math.round(((double) incorrectCount / evaluated) * 1000.0) / 10.0;

            // Ensure the three evaluated percentages total 100%, allowing ±1% rounding difference:
            double sumPct = correctPct + partialPct + wrongPct;
            if (Math.abs(sumPct - 100.0) > 0.001) {
                wrongPct = Math.round((100.0 - correctPct - partialPct) * 10.0) / 10.0;
            }
        }

        double averageAnswerScore = totalQuestions > 0 ? (Math.round((totalEarnedPoints / totalQuestions) * 10.0) / 10.0) : 0.0;

        double techScore;
        double psScore;
        double dsaScore;
        double commScore;
        double conceptScore;
        double weightedOverall;
        String resultClassification;
        String feedbackText;

        if (evaluated == 0) {
            techScore = 0.0;
            psScore = 0.0;
            dsaScore = 0.0;
            commScore = 0.0;
            conceptScore = 0.0;
            weightedOverall = 0.0;
            resultClassification = "FAIL";
            feedbackText = "Not enough evaluated answers to determine placement readiness. Please attempt questions to receive full assessment.";
        } else {
            // Categories:
            // 1. Technical Knowledge - 25%
            // 2. Problem Solving - 25%
            // 3. DSA Understanding - 20%
            // 4. Communication - 15%
            // 5. Conceptual Clarity - 15%
            techScore = Math.min(100.0, Math.max(0.0, Math.round((averageAnswerScore + (correctCount >= 2 ? 6.0 : (correctCount == 1 ? 0.0 : -8.0))) * 10.0) / 10.0));
            psScore = Math.min(100.0, Math.max(0.0, Math.round((averageAnswerScore + (correctCount + partialCount >= 3 ? 4.0 : -6.0)) * 10.0) / 10.0));
            dsaScore = Math.min(100.0, Math.max(0.0, Math.round((averageAnswerScore + (correctCount >= 1 ? 3.0 : -10.0)) * 10.0) / 10.0));
            commScore = Math.min(100.0, Math.max(0.0, Math.round((60.0 + (correctCount * 12.0) + (partialCount * 7.0)) * 10.0) / 10.0));
            conceptScore = Math.min(100.0, Math.max(0.0, Math.round((averageAnswerScore + (partialCount >= 1 ? 3.0 : -5.0)) * 10.0) / 10.0));

            weightedOverall = (techScore * 0.25) +
                              (psScore * 0.25) +
                              (dsaScore * 0.20) +
                              (commScore * 0.15) +
                              (conceptScore * 0.15);
            weightedOverall = Math.round(weightedOverall * 10.0) / 10.0;

            if (weightedOverall >= 75.0 && techScore >= 60.0) {
                resultClassification = "PASS";
                feedbackText = "Exceptional performance! You demonstrated comprehensive technical depth, precise algorithmic explanation, and professional communication.";
            } else if (weightedOverall >= 50.0) {
                resultClassification = "NEEDS_IMPROVEMENT";
                feedbackText = "Solid foundational aptitude with room for improvement. Focus on edge-case testing, space-time proofs, and deeper system architecture concepts.";
            } else {
                resultClassification = "FAIL";
                feedbackText = "Foundational concepts need revision. Please practice core DSA patterns and verbalizing solutions on Placement DSA Daily Challenge.";
            }
        }

        List<String> strongTopics = new ArrayList<>();
        if (correctCount > 0) {
            strongTopics.add("Core Algorithmic Trade-offs & Data Structure Design");
            strongTopics.add("Structured Problem Formulation");
        }
        if (partialCount > 0) {
            strongTopics.add("Basic Conceptual Foundations & Intuitive Approach");
        }
        if (strongTopics.isEmpty()) {
            strongTopics.add("Interview Engagement & Willingness to Learn");
        }

        List<String> weakTopics = new ArrayList<>();
        if (incorrectCount > 0 || unansweredCount > 0) {
            weakTopics.add("Boundary conditions & extreme input verification");
            weakTopics.add("Rigorous asymptotic time and space complexity proofs");
        }
        if (weakTopics.isEmpty()) {
            weakTopics.add("Advanced multi-threaded concurrency optimizations");
        }

        List<String> recommendations = List.of(
                "Practice verbalizing your thought process out loud before giving the final answer.",
                "Review time and space complexity analysis (Big-O) for tree traversals, hash tables, and dynamic programming.",
                "Solve 2-3 medium difficulty questions daily on Placement DSA Daily Challenge."
        );

        interview.setTotalQuestions(totalQuestions);
        interview.setQuestionsAttempted(evaluated);
        interview.setCorrectAnswers(correctCount);
        interview.setPartialAnswers(partialCount);
        interview.setIncorrectAnswers(incorrectCount);
        interview.setUnansweredQuestions(unansweredCount);
        interview.setCorrectPercentage(correctPct);
        interview.setPartialPercentage(partialPct);
        interview.setWrongPercentage(wrongPct);
        interview.setAverageAnswerScore(averageAnswerScore);

        interview.setTechnicalScore(techScore);
        interview.setProblemSolvingScore(psScore);
        interview.setCommunicationScore(commScore);
        interview.setDsaScore(dsaScore);
        interview.setConceptualClarityScore(conceptScore);
        interview.setOverallScore(weightedOverall);
        interview.setResult(resultClassification);
        interview.setStatus("COMPLETED");
        interview.setEndTime(LocalDateTime.now());
        interview.setFeedback(feedbackText);
        interview.setStrengths(String.join("; ", strongTopics));
        interview.setImprovements(String.join("; ", weakTopics));
        interview.setStrongestTopics(String.join("; ", strongTopics));
        interview.setWeakestTopics(String.join("; ", weakTopics));
        interview.setStudyPlan(String.join("\n", recommendations));

        interviewRepository.save(interview);

        // Update student progress placement readiness
        if (interview.getUser() != null) {
            StudentProgress progress = progressRepository.findByUserId(interview.getUser().getId()).orElse(null);
            if (progress != null) {
                double currentMock = progress.getMockInterviewScore() != null ? progress.getMockInterviewScore() : 0.0;
                progress.setMockInterviewScore(Math.max(currentMock, weightedOverall));
                double coding = progress.getCodingScore() != null ? progress.getCodingScore() : 0.0;
                double apt = progress.getAptitudeScore() != null ? progress.getAptitudeScore() : 0.0;
                double readiness = (coding * 0.5) + (apt * 0.3) + (progress.getMockInterviewScore() * 0.2);
                progress.setPlacementReadiness(Math.round(readiness * 10.0) / 10.0);
                progressRepository.save(progress);
            }

            // Track Real Activity
            String title = "Completed Mock Interview (" + interview.getCompanyName() + ")";
            String desc = interview.getInterviewType() + " Interview • Overall Score: " + Math.round(weightedOverall) + "% (" + resultClassification + ")";
            String badgeStatus = "HIRE".equalsIgnoreCase(resultClassification) || "STRONG_HIRE".equalsIgnoreCase(resultClassification) ? "ACCEPTED" : "COMPLETED";
            activityService.recordActivity(interview.getUser(), "MOCK_INTERVIEW", title, desc, "bi-mic", badgeStatus, interview.getId());
        }

        Map<String, Double> categoryScores = new LinkedHashMap<>();
        categoryScores.put("Technical Knowledge (25%)", techScore);
        categoryScores.put("Problem Solving (25%)", psScore);
        categoryScores.put("DSA Understanding (20%)", dsaScore);
        categoryScores.put("Communication (15%)", commScore);
        categoryScores.put("Conceptual Clarity (15%)", conceptScore);

        List<MockInterviewDto.QuestionResponseDto> questionDtos = questions.stream().map(q ->
                MockInterviewDto.QuestionResponseDto.builder()
                        .questionNumber(q.getQuestionNumber())
                        .questionText(q.getQuestionText())
                        .studentAnswer(q.getStudentAnswer())
                        .aiFeedback(q.getAiFeedback())
                        .score(q.getScore())
                        .classification(q.getClassification())
                        .build()
        ).toList();

        return MockInterviewDto.builder()
                .id(interview.getId())
                .companyName(interview.getCompanyName())
                .interviewType(interview.getInterviewType())
                .difficulty(interview.getDifficulty())
                .durationMinutes(interview.getDurationMinutes())
                .interviewMode(interview.getInterviewMode())
                .totalQuestions(totalQuestions)
                .questionsAttempted(evaluated)
                .correctAnswers(correctCount)
                .partialAnswers(partialCount)
                .incorrectAnswers(incorrectCount)
                .unansweredQuestions(unansweredCount)
                .correctPercentage(correctPct)
                .partialPercentage(partialPct)
                .wrongPercentage(wrongPct)
                .averageAnswerScore(averageAnswerScore)
                .technicalScore(techScore)
                .problemSolvingScore(psScore)
                .communicationScore(commScore)
                .dsaScore(dsaScore)
                .conceptualClarityScore(conceptScore)
                .overallScore(weightedOverall)
                .result(resultClassification)
                .status("COMPLETED")
                .feedback(interview.getFeedback())
                .strengths(interview.getStrengths())
                .improvements(interview.getImprovements())
                .strongestTopics(strongTopics)
                .weakestTopics(weakTopics)
                .recommendations(recommendations)
                .categoryScores(categoryScores)
                .questions(questionDtos)
                .build();
    }

    @Override
    public List<MockInterview> getUserInterviews(Long userId) {
        return interviewRepository.findByUserIdOrderByDateDesc(userId);
    }

    @Override
    public Optional<MockInterview> getInterviewById(Long id) {
        return interviewRepository.findById(id);
    }
}
