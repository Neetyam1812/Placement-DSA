package com.placement.dsa.controller;

import com.placement.dsa.dto.CodeExecutionRequest;
import com.placement.dsa.dto.CodeExecutionResponse;
import com.placement.dsa.entity.Submission;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.CodeExecutionService;
import com.placement.dsa.service.SubmissionService;
import com.placement.dsa.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;
    private final CodeExecutionService codeExecutionService;
    private final UserService userService;

    public SubmissionController(SubmissionService submissionService,
                                CodeExecutionService codeExecutionService,
                                UserService userService) {
        this.submissionService = submissionService;
        this.codeExecutionService = codeExecutionService;
        this.userService = userService;
    }

    @PostMapping("/run")
    public ResponseEntity<CodeExecutionResponse> runCode(@RequestBody CodeExecutionRequest request) {
        CodeExecutionResponse response = codeExecutionService.executeCode(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CodeExecutionResponse> submitCode(@RequestBody CodeExecutionRequest request) {
        User user = userService.getCurrentUser();
        CodeExecutionResponse response = submissionService.submitSolution(request, user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<Submission>> getUserSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getUserSubmissions(id));
    }

    @GetMapping("/problem/{id}")
    public ResponseEntity<List<Submission>> getProblemSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getProblemSubmissions(id));
    }
}
