package com.placement.dsa.controller;

import com.placement.dsa.dto.AptitudeResultDto;
import com.placement.dsa.dto.AptitudeSubmissionDto;
import com.placement.dsa.entity.AptitudeQuestion;
import com.placement.dsa.entity.AptitudeResult;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.AptitudeService;
import com.placement.dsa.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/aptitude")
public class AptitudeController {

    private final AptitudeService aptitudeService;
    private final UserService userService;

    public AptitudeController(AptitudeService aptitudeService, UserService userService) {
        this.aptitudeService = aptitudeService;
        this.userService = userService;
    }

    @GetMapping("/questions")
    public ResponseEntity<List<AptitudeQuestion>> getQuestions(@RequestParam(required = false) String category) {
        return ResponseEntity.ok(aptitudeService.getQuestionsByCategory(category));
    }

    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startExam(@RequestBody(required = false) Map<String, String> request) {
        User user = userService.getCurrentUser();
        String category = (request != null && request.containsKey("category")) ? request.get("category") : "Mixed Aptitude Test";
        String difficulty = (request != null && request.containsKey("difficulty")) ? request.get("difficulty") : "Medium";

        AptitudeResult exam = aptitudeService.startNewDynamicExam(user, category, difficulty);

        Map<String, Object> response = new HashMap<>();
        response.put("examId", exam.getId());
        response.put("category", exam.getCategory());
        response.put("difficulty", exam.getDifficulty());
        response.put("totalQuestions", exam.getTotalQuestions());
        response.put("durationMinutes", 15);
        response.put("status", exam.getStatus());
        response.put("startTime", exam.getStartTime());
        response.put("expiryTime", exam.getExpiryTime());
        response.put("redirectUrl", "/aptitude/exam/" + exam.getId());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/exam/{id}")
    public ResponseEntity<Map<String, Object>> getExamDetails(@PathVariable Long id) {
        User user = userService.getCurrentUser();
        AptitudeResult exam = aptitudeService.getExamById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + id));

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);

        // Strip correctOption and explanation so client cannot inspect developer tools during active test
        List<Map<String, Object>> sanitizedQuestions = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            AptitudeQuestion q = questions.get(i);
            Map<String, Object> map = new HashMap<>();
            map.put("questionId", q.getId());
            map.put("questionNumber", i + 1);
            map.put("question", q.getQuestion());
            map.put("optionA", q.getOptionA());
            map.put("optionB", q.getOptionB());
            map.put("optionC", q.getOptionC());
            map.put("optionD", q.getOptionD());
            map.put("category", q.getCategory());
            map.put("subTopic", q.getSubTopic());
            map.put("difficulty", q.getDifficulty());
            sanitizedQuestions.add(map);
        }

        long remainingSeconds = 900;
        if (exam.getExpiryTime() != null) {
            remainingSeconds = Math.max(0, Duration.between(LocalDateTime.now(), exam.getExpiryTime()).getSeconds());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("examId", exam.getId());
        response.put("category", exam.getCategory());
        response.put("difficulty", exam.getDifficulty());
        response.put("totalQuestions", questions.size());
        response.put("remainingSeconds", remainingSeconds);
        response.put("status", exam.getStatus());
        response.put("questions", sanitizedQuestions);
        response.put("savedAnswers", exam.getUserAnswersJson());
        response.put("markedForReview", exam.getMarkedForReviewJson());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/exam/{id}/submit")
    public ResponseEntity<AptitudeResultDto> submitExam(@PathVariable Long id, @RequestBody AptitudeSubmissionDto submissionDto) {
        User user = userService.getCurrentUser();
        AptitudeResultDto result = aptitudeService.submitExam(id, submissionDto.getAnswers(),
                submissionDto.getMarkedForReview(), submissionDto.getTimeTakenSeconds(), user);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/submit")
    public ResponseEntity<AptitudeResultDto> submitTest(@RequestBody AptitudeSubmissionDto submissionDto) {
        User user = userService.getCurrentUser();
        AptitudeResultDto result = aptitudeService.evaluateAndSaveSubmission(submissionDto, user);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/exam/{id}/result")
    public ResponseEntity<AptitudeResultDto> getResult(@PathVariable Long id) {
        User user = userService.getCurrentUser();
        AptitudeResultDto result = aptitudeService.getExamResultDetails(id, user);
        return ResponseEntity.ok(result);
    }
}

