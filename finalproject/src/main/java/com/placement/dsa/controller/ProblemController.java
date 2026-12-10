package com.placement.dsa.controller;

import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.Submission;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.ProblemService;
import com.placement.dsa.service.SubmissionService;
import com.placement.dsa.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService problemService;
    private final SubmissionService submissionService;
    private final UserService userService;

    public ProblemController(ProblemService problemService,
                             SubmissionService submissionService,
                             UserService userService) {
        this.problemService = problemService;
        this.submissionService = submissionService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<DailyProblem>> getAllProblems(@RequestParam(required = false) String search,
                                                             @RequestParam(required = false) String difficulty,
                                                             @RequestParam(required = false) String topic) {
        List<DailyProblem> raw = isCurrentUserAdmin()
                ? problemService.searchProblems(search, difficulty, topic)
                : problemService.searchPublishedProblems(search, difficulty, topic);
        return ResponseEntity.ok(raw.stream().map(this::sanitizeProblemForPublicApi).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyProblem> getProblemById(@PathVariable Long id) {
        Optional<DailyProblem> opt = problemService.getProblemById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        DailyProblem problem = opt.get();
        if (!problem.isPublished() && !isCurrentUserAdmin()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(sanitizeProblemForPublicApi(problem));
    }

    @PostMapping("/{id}/solution")
    public ResponseEntity<Map<String, Object>> revealSolution(@PathVariable Long id) {
        Optional<DailyProblem> opt = problemService.getProblemById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        DailyProblem problem = opt.get();
        if (!problem.isPublished() && !isCurrentUserAdmin()) {
            return ResponseEntity.notFound().build();
        }

        Map<String, String> solutions = new LinkedHashMap<>();
        solutions.put("Java", problem.getSolutionCodeJava() != null ? problem.getSolutionCodeJava() : "// Reference Java solution unavailable.");
        solutions.put("Python", problem.getSolutionCodePython() != null ? problem.getSolutionCodePython() : "# Reference Python solution unavailable.");
        solutions.put("C++", problem.getSolutionCodeCpp() != null ? problem.getSolutionCodeCpp() : "// Reference C++ solution unavailable.");
        solutions.put("C", problem.getSolutionCodeC() != null
                ? problem.getSolutionCodeC()
                : (problem.getSolutionCodeCpp() != null ? problem.getSolutionCodeCpp() : "// Reference C solution unavailable."));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("revealed", true);
        body.put("problemId", problem.getId());
        body.put("approach", problem.getSolutionApproach() != null ? problem.getSolutionApproach() : "Refer to complexity hints and reference code below.");
        body.put("timeComplexity", problem.getExpectedTimeComplexity());
        body.put("spaceComplexity", problem.getExpectedSpaceComplexity());
        body.put("solutions", solutions);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{id}/next")
    public ResponseEntity<Map<String, Object>> getNextProblem(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        Optional<DailyProblem> nextOpt = problemService.getNextPublishedProblem(id, userId);

        Map<String, Object> body = new LinkedHashMap<>();
        if (nextOpt.isPresent()) {
            DailyProblem next = nextOpt.get();
            body.put("hasNext", true);
            body.put("nextProblemId", next.getId());
            body.put("nextProblemTitle", next.getTitle());
            body.put("difficulty", next.getDifficulty());
            body.put("topic", next.getTopic());
        } else {
            body.put("hasNext", false);
        }
        return ResponseEntity.ok(body);
    }

    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<Map<String, Object>>> getUserSubmissionsForProblem(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return ResponseEntity.ok(List.of());
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        List<Submission> recent = submissionService.getUserProblemSubmissions(currentUser.getId(), id);
        List<Map<String, Object>> payload = new ArrayList<>();
        for (Submission sub : recent) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", sub.getId());
            row.put("language", sub.getLanguage());
            row.put("status", sub.getStatus());
            row.put("passedTestCases", sub.getPassedTestCases());
            row.put("totalTestCases", sub.getTotalTestCases());
            row.put("executionTimeMs", sub.getExecutionTimeMs());
            row.put("timeComplexity", sub.getTimeComplexity());
            row.put("spaceComplexity", sub.getSpaceComplexity());
            row.put("submittedAt", sub.getSubmittedAt() != null ? sub.getSubmittedAt().format(fmt) : "Just now");
            payload.add(row);
        }
        return ResponseEntity.ok(payload);
    }

    @GetMapping("/topics")
    public ResponseEntity<List<String>> getAllTopics() {
        return ResponseEntity.ok(problemService.getAllTopics());
    }

    private boolean isCurrentUserAdmin() {
        User u = userService.getCurrentUser();
        return u != null && u.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
    }

    private DailyProblem sanitizeProblemForPublicApi(DailyProblem p) {
        return DailyProblem.builder()
                .id(p.getId())
                .title(p.getTitle())
                .slug(p.getSlug())
                .description(p.getDescription())
                .difficulty(p.getDifficulty())
                .topic(p.getTopic())
                .constraints(p.getConstraints())
                .inputFormat(p.getInputFormat())
                .outputFormat(p.getOutputFormat())
                .sampleInput(p.getSampleInput())
                .sampleOutput(p.getSampleOutput())
                .examples(p.getExamples())
                .starterCodeJava(p.getStarterCodeJava())
                .starterCodePython(p.getStarterCodePython())
                .starterCodeCpp(p.getStarterCodeCpp())
                .starterCodeC(p.getStarterCodeC())
                .expectedTimeComplexity(p.getExpectedTimeComplexity())
                .expectedSpaceComplexity(p.getExpectedSpaceComplexity())
                .sourceType(p.getSourceType())
                .sourceName(p.getSourceName())
                .sourceUrl(p.getSourceUrl())
                .companyName(p.getCompanyName())
                .roleName(p.getRoleName())
                .reportedYear(p.getReportedYear())
                .verificationStatus(p.getVerificationStatus())
                .published(p.getPublished())
                .companies(p.getCompanies())
                .build();
    }
}
