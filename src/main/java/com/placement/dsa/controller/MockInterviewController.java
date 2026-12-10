package com.placement.dsa.controller;

import com.placement.dsa.dto.MockInterviewDto;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.MockInterviewQuestionRepository;
import com.placement.dsa.service.MockInterviewService;
import com.placement.dsa.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST controller for mock interview operations.
 * Provides endpoints to configure, conduct, chat (voice-to-voice transcript),
 * and evaluate placement mock interviews.
 */
@RestController
@RequestMapping("/api/interview")
public class MockInterviewController {

    private final MockInterviewService mockInterviewService;
    private final UserService userService;
    private final MockInterviewQuestionRepository questionRepository;

    public MockInterviewController(MockInterviewService mockInterviewService,
                                   UserService userService,
                                   MockInterviewQuestionRepository questionRepository) {
        this.mockInterviewService = mockInterviewService;
        this.userService = userService;
        this.questionRepository = questionRepository;
    }

    public static class StartRequest {
        public String companyName;
        public String interviewType;
        public String difficulty;
        public Integer duration;
        public String interviewMode;
    }

    public static class ChatRequest {
        public String message;
        public Integer questionNumber;
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/interview/avatar/config – Digital Human Avatar Capabilities
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/avatar/config")
    public ResponseEntity<Map<String, Object>> getAvatarConfig() {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("success", true);
        resp.put("engine", "Photorealistic Synthetic Digital Human (Native Real-Time Rig + WebRTC Adapter)");
        resp.put("realtimeLipSync", true);
        resp.put("eyeBlinking", true);
        resp.put("headMotion", true);
        resp.put("gender", "male");

        List<Map<String, String>> avatars = List.of(
                Map.of(
                        "id", "male",
                        "name", "Alex Vance",
                        "title", "Lead Technical Interviewer",
                        "attire", "Light Blue Formal Oxford Shirt, Seated at Executive Office Desk",
                        "background", "Professional Office with Bookshelves and Ambient Natural Lighting",
                        "voice", "Male Professional Conversational (en-US)"
                )
        );
        resp.put("avatars", avatars);
        return ResponseEntity.ok(resp);
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/interview/start – Create and persist a new mock interview session
    // ──────────────────────────────────────────────────────────────────────
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startInterview(
            @RequestBody(required = false) StartRequest requestBody,
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) String interviewType,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) Integer duration,
            @RequestParam(required = false) String interviewMode) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated. Please log in first."));
        }

        String finalCompany = (requestBody != null && requestBody.companyName != null && !requestBody.companyName.isBlank())
                ? requestBody.companyName : (companyName != null ? companyName : "Microsoft");

        String finalType = (requestBody != null && requestBody.interviewType != null && !requestBody.interviewType.isBlank())
                ? requestBody.interviewType : (interviewType != null ? interviewType : "Technical");

        String finalDiff = (requestBody != null && requestBody.difficulty != null && !requestBody.difficulty.isBlank())
                ? requestBody.difficulty : (difficulty != null ? difficulty : "Medium");

        Integer finalDuration = (requestBody != null && requestBody.duration != null && requestBody.duration > 0)
                ? requestBody.duration : (duration != null && duration > 0 ? duration : 20);

        String finalMode = (requestBody != null && requestBody.interviewMode != null && !requestBody.interviewMode.isBlank())
                ? requestBody.interviewMode : (interviewMode != null ? interviewMode : "voice");

        try {
            MockInterview interview = mockInterviewService.createMockInterview(
                    finalCompany, finalType, finalDiff, finalDuration, finalMode, currentUser);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("success", true);
            response.put("interviewId", interview.getId());
            response.put("companyName", interview.getCompanyName());
            response.put("interviewType", interview.getInterviewType());
            response.put("difficulty", interview.getDifficulty());
            response.put("durationMinutes", interview.getDurationMinutes());
            response.put("interviewMode", interview.getInterviewMode());
            response.put("status", interview.getStatus());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", "Failed to initialize interview: " + e.getMessage()));
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/interview/{id}/chat – Interactive AI Voice / Chat Engine
    // ──────────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/chat")
    public ResponseEntity<?> chat(
            @PathVariable Long id,
            @RequestBody(required = false) ChatRequest requestBody,
            @RequestParam(required = false) String message) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated"));
        }

        Optional<MockInterview> optInterview = mockInterviewService.getInterviewById(id);
        if (optInterview.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Interview not found: " + id));
        }

        MockInterview interview = optInterview.get();
        if (interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "You do not have permission to access this interview"));
        }

        String userMsg = (requestBody != null && requestBody.message != null)
                ? requestBody.message : (message != null ? message : "");

        try {
            Map<String, Object> chatReply = mockInterviewService.handleChatMessage(id, userMsg);
            return ResponseEntity.ok(chatReply);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "error", "Chat processing failed: " + e.getMessage()));
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/interview/{id}/answer – Submit answer to a specific question
    // ──────────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/answer")
    public ResponseEntity<?> submitAnswer(
            @PathVariable Long id,
            @RequestParam Integer questionNumber,
            @RequestParam String answer) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated"));
        }

        Optional<MockInterview> optInterview = mockInterviewService.getInterviewById(id);
        if (optInterview.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Interview not found: " + id));
        }

        MockInterview interview = optInterview.get();
        if (interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "You do not have permission to access this interview"));
        }

        try {
            MockInterviewDto evaluation = mockInterviewService.submitInterviewAnswer(id, questionNumber, answer);
            return ResponseEntity.ok(evaluation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // POST /api/interview/{id}/end – Conclude interview and compute scorecard
    // ──────────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/end")
    public ResponseEntity<?> endInterview(@PathVariable Long id) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated"));
        }

        Optional<MockInterview> optInterview = mockInterviewService.getInterviewById(id);
        if (optInterview.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Interview not found: " + id));
        }

        MockInterview interview = optInterview.get();
        if (interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "You do not have permission to access this interview"));
        }

        try {
            MockInterviewDto finalEvaluation = mockInterviewService.finalizeInterview(id);
            return ResponseEntity.ok(finalEvaluation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/interview/{id} – Retrieve full interview state & questions
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getInterview(@PathVariable Long id) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated"));
        }

        Optional<MockInterview> optInterview = mockInterviewService.getInterviewById(id);
        if (optInterview.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Interview not found: " + id));
        }

        MockInterview interview = optInterview.get();
        if (interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "You do not have permission to access this interview"));
        }

        List<MockInterviewQuestion> questions =
                questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(id);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("interviewId", interview.getId());
        response.put("companyName", interview.getCompanyName());
        response.put("interviewType", interview.getInterviewType());
        response.put("difficulty", interview.getDifficulty());
        response.put("durationMinutes", interview.getDurationMinutes());
        response.put("interviewMode", interview.getInterviewMode());
        response.put("status", interview.getStatus());
        response.put("result", interview.getResult());
        response.put("totalQuestions", interview.getTotalQuestions() != null ? interview.getTotalQuestions() : questions.size());
        response.put("questionsAttempted", interview.getQuestionsAttempted());
        response.put("correctAnswers", interview.getCorrectAnswers());
        response.put("partialAnswers", interview.getPartialAnswers());
        response.put("incorrectAnswers", interview.getIncorrectAnswers());
        response.put("unansweredQuestions", interview.getUnansweredQuestions());
        response.put("correctPercentage", interview.getCorrectPercentage());
        response.put("partialPercentage", interview.getPartialPercentage());
        response.put("wrongPercentage", interview.getWrongPercentage());
        response.put("averageAnswerScore", interview.getAverageAnswerScore());
        response.put("technicalScore", interview.getTechnicalScore());
        response.put("problemSolvingScore", interview.getProblemSolvingScore());
        response.put("dsaScore", interview.getDsaScore());
        response.put("communicationScore", interview.getCommunicationScore());
        response.put("conceptualClarityScore", interview.getConceptualClarityScore());
        response.put("overallScore", interview.getOverallScore());
        response.put("feedback", interview.getFeedback());
        response.put("strengths", interview.getStrengths());
        response.put("improvements", interview.getImprovements());
        response.put("date", interview.getDate());

        List<Map<String, Object>> questionList = questions.stream().map(q -> {
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("questionNumber", q.getQuestionNumber());
            qMap.put("questionText", q.getQuestionText());
            qMap.put("studentAnswer", q.getStudentAnswer());
            qMap.put("aiFeedback", q.getAiFeedback());
            qMap.put("score", q.getScore());
            qMap.put("classification", q.getClassification());
            return qMap;
        }).collect(Collectors.toList());

        response.put("questions", questionList);

        return ResponseEntity.ok(response);
    }

    // ──────────────────────────────────────────────────────────────────────
    // GET /api/interview/{id}/transcript – Formatted conversation transcript
    // ──────────────────────────────────────────────────────────────────────
    @GetMapping("/{id}/transcript")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getTranscript(@PathVariable Long id) {

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "error", "User not authenticated"));
        }

        Optional<MockInterview> optInterview = mockInterviewService.getInterviewById(id);
        if (optInterview.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "Interview not found: " + id));
        }

        MockInterview interview = optInterview.get();
        if (interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "You do not have permission to access this interview"));
        }

        List<MockInterviewQuestion> questions =
                questionRepository.findByMockInterviewIdOrderByQuestionNumberAsc(id);

        List<Map<String, Object>> transcript = new ArrayList<>();

        for (MockInterviewQuestion q : questions) {
            Map<String, Object> interviewerEntry = new LinkedHashMap<>();
            interviewerEntry.put("role", "interviewer");
            interviewerEntry.put("questionNumber", q.getQuestionNumber());
            interviewerEntry.put("content", q.getQuestionText());
            transcript.add(interviewerEntry);

            if (q.getStudentAnswer() != null && !q.getStudentAnswer().isBlank()) {
                Map<String, Object> studentEntry = new LinkedHashMap<>();
                studentEntry.put("role", "student");
                studentEntry.put("questionNumber", q.getQuestionNumber());
                studentEntry.put("content", q.getStudentAnswer());
                transcript.add(studentEntry);
            }

            if (q.getAiFeedback() != null && !q.getAiFeedback().isBlank()) {
                Map<String, Object> feedbackEntry = new LinkedHashMap<>();
                feedbackEntry.put("role", "feedback");
                feedbackEntry.put("questionNumber", q.getQuestionNumber());
                feedbackEntry.put("content", q.getAiFeedback());
                feedbackEntry.put("score", q.getScore());
                transcript.add(feedbackEntry);
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("interviewId", interview.getId());
        response.put("companyName", interview.getCompanyName());
        response.put("interviewType", interview.getInterviewType());
        response.put("status", interview.getStatus());
        response.put("transcript", transcript);

        return ResponseEntity.ok(response);
    }
}
