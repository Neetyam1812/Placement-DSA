package com.placement.dsa.controller;

import com.placement.dsa.dto.AccountPreferencesDto;
import com.placement.dsa.dto.AccountProfileDto;
import com.placement.dsa.dto.AptitudeResultDto;
import com.placement.dsa.dto.ChangeEmailDto;
import com.placement.dsa.dto.ChangePasswordDto;
import com.placement.dsa.dto.PaperGenerationDto;
import com.placement.dsa.dto.ProgressSummaryDto;
import com.placement.dsa.entity.*;
import com.placement.dsa.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
public class WebController {

    private final UserService userService;
    private final ProblemService problemService;
    private final DailyChallengeService dailyChallengeService;
    private final CompanyService companyService;
    private final AptitudeService aptitudeService;
    private final MockInterviewService mockInterviewService;
    private final AcademicPaperService academicPaperService;
    private final AnalyticsService analyticsService;
    private final SubmissionService submissionService;
    private final com.placement.dsa.service.ActivityService activityService;
    private final EmailService emailService;

    public WebController(UserService userService,
                         ProblemService problemService,
                         DailyChallengeService dailyChallengeService,
                         CompanyService companyService,
                         AptitudeService aptitudeService,
                         MockInterviewService mockInterviewService,
                         AcademicPaperService academicPaperService,
                         AnalyticsService analyticsService,
                         SubmissionService submissionService,
                         com.placement.dsa.service.ActivityService activityService,
                         EmailService emailService) {
        this.userService = userService;
        this.problemService = problemService;
        this.dailyChallengeService = dailyChallengeService;
        this.companyService = companyService;
        this.aptitudeService = aptitudeService;
        this.mockInterviewService = mockInterviewService;
        this.academicPaperService = academicPaperService;
        this.analyticsService = analyticsService;
        this.submissionService = submissionService;
        this.activityService = activityService;
        this.emailService = emailService;
    }

    @GetMapping("/")
    public String index(Model model) {
        DailyChallenge today = dailyChallengeService.getTodayChallenge();
        model.addAttribute("dailyChallenge", today);
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("problems", problemService.getPublishedProblems().stream().limit(6).toList());
        return "index";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        return "index";
    }

    @GetMapping("/features")
    public String features(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        return "index";
    }

    @GetMapping("/how-it-works")
    public String howItWorks(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User currentUser = userService.getCurrentUser();
        model.addAttribute("user", currentUser);

        if (currentUser != null) {
            ProgressSummaryDto progress = analyticsService.getStudentProgressSummary(currentUser.getId());
            model.addAttribute("progress", progress);
            model.addAttribute("recentActivities", activityService.getRecentActivities(currentUser.getId()));
        } else {
            model.addAttribute("recentActivities", List.of());
        }

        model.addAttribute("recommendedTopics", List.of("Dynamic Programming", "Graph Algorithms", "Binary Trees"));
        return "dashboard";
    }

    @GetMapping("/daily-challenge")
    public String dailyChallenge(Model model) {
        DailyChallenge today = dailyChallengeService.getTodayChallenge();
        User currentUser = userService.getCurrentUser();
        boolean isAdmin = isAdminUser(currentUser);
        List<DailyProblem> visibleProblems = isAdmin ? problemService.getAllProblems() : problemService.getPublishedProblems();

        DailyProblem activeProblem = (today != null && today.getProblem() != null && (isAdmin || today.getProblem().isPublished()))
                ? today.getProblem()
                : (!visibleProblems.isEmpty() ? visibleProblems.get(0) : null);

        model.addAttribute("todayChallenge", today);
        model.addAttribute("problem", activeProblem);
        model.addAttribute("allProblems", visibleProblems);
        model.addAttribute("user", currentUser);
        return "daily-challenge";
    }


    @GetMapping("/problems")
    public String problems(@RequestParam(required = false) String search,
                           @RequestParam(required = false) String difficulty,
                           @RequestParam(required = false) String topic,
                           Model model) {
        User currentUser = userService.getCurrentUser();
        boolean isAdmin = isAdminUser(currentUser);
        List<DailyProblem> problemList = isAdmin
                ? problemService.searchProblems(search, difficulty, topic)
                : problemService.searchPublishedProblems(search, difficulty, topic);
        model.addAttribute("problems", problemList);
        model.addAttribute("topics", problemService.getAllTopics());
        model.addAttribute("selectedSearch", search);
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("selectedTopic", topic);
        if (currentUser != null) {
            List<Submission> userSubs = submissionService.getUserSubmissions(currentUser.getId());
            java.util.Set<Long> solvedIds = userSubs.stream()
                    .filter(s -> s.getProblem() != null && "ACCEPTED".equalsIgnoreCase(s.getStatus()))
                    .map(s -> s.getProblem().getId())
                    .collect(java.util.stream.Collectors.toSet());
            java.util.Set<Long> attemptedIds = userSubs.stream()
                    .filter(s -> s.getProblem() != null)
                    .map(s -> s.getProblem().getId())
                    .collect(java.util.stream.Collectors.toSet());
            model.addAttribute("solvedProblemIds", solvedIds);
            model.addAttribute("attemptedProblemIds", attemptedIds);
        }
        return "problems";
    }

    @GetMapping({"/compiler", "/code", "/code-practice", "/practice", "/solve", "/playground", "/editor"})
    public String legacyPracticeRedirect() {
        return "redirect:/daily-challenge";
    }


    @GetMapping({"/problems/{id}", "/solve/{id}"})
    public String solveProblem(@PathVariable Long id, Model model) {
        User currentUser = userService.getCurrentUser();
        boolean isAdmin = isAdminUser(currentUser);

        Optional<DailyProblem> requestedOpt = problemService.getProblemById(id);
        DailyProblem problem;
        if (requestedOpt.isPresent()) {
            DailyProblem candidate = requestedOpt.get();
            if (!candidate.isPublished() && !isAdmin) {
                return "redirect:/problems?unavailable=true";
            }
            problem = candidate;
        } else {
            List<DailyProblem> visible = isAdmin ? problemService.getAllProblems() : problemService.getPublishedProblems();
            problem = visible.isEmpty() ? null : visible.get(0);
        }

        if (problem == null) {
            return "redirect:/problems";
        }

        String initialSubmissionState = "NOT_SUBMITTED";
        String latestSubmissionStatus = null;
        List<Submission> recentSubmissions = List.of();
        if (currentUser != null) {
            recentSubmissions = submissionService.getUserProblemSubmissions(currentUser.getId(), problem.getId());
            boolean hasAccepted = recentSubmissions.stream()
                    .anyMatch(s -> "ACCEPTED".equalsIgnoreCase(s.getStatus()));
            if (hasAccepted) {
                initialSubmissionState = "ACCEPTED";
                latestSubmissionStatus = "ACCEPTED";
            } else if (!recentSubmissions.isEmpty()) {
                initialSubmissionState = "ATTEMPTED";
                latestSubmissionStatus = recentSubmissions.get(0).getStatus();
            }
        }

        DailyProblem nextProblem = problemService
                .getNextPublishedProblem(problem.getId(), currentUser != null ? currentUser.getId() : null)
                .orElse(null);

        model.addAttribute("problem", problem);
        model.addAttribute("user", currentUser);
        model.addAttribute("initialSubmissionState", initialSubmissionState);
        model.addAttribute("latestSubmissionStatus", latestSubmissionStatus);
        model.addAttribute("recentSubmissions", recentSubmissions);
        model.addAttribute("nextProblem", nextProblem);
        return "solve";
    }

    private boolean isAdminUser(User user) {
        return user != null && user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
    }



    @GetMapping("/companies")
    public String companies(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        return "companies";
    }

    @GetMapping("/companies/{slug}")
    public String companyDetail(@PathVariable String slug, Model model) {
        Company company = companyService.getCompanyBySlug(slug)
                .orElseGet(() -> {
                    try {
                        Long id = Long.parseLong(slug);
                        return companyService.getCompanyById(id).orElse(null);
                    } catch (Exception e) {
                        return null;
                    }
                });

        if (company == null) {
            return "redirect:/companies";
        }

        model.addAttribute("company", company);
        model.addAttribute("practiceProblems", problemService.getPublishedProblemsByCompanyId(company.getId()));
        return "company-details";
    }

    @GetMapping("/aptitude")
    public String aptitudeHub(Model model) {
        User user = userService.getCurrentUser();
        model.addAttribute("tests", aptitudeService.getAllTests());
        model.addAttribute("questionsCount", aptitudeService.getAllQuestions().size());
        if (user != null) {
            model.addAttribute("userHistory", aptitudeService.getUserResults(user.getId()));
        }
        return "aptitude";
    }

    @GetMapping("/aptitude/start")
    public String startAptitudeExam(@RequestParam(defaultValue = "Mixed Aptitude Test") String category,
                                   @RequestParam(defaultValue = "Medium") String difficulty) {
        User user = userService.getCurrentUser();
        AptitudeResult exam = aptitudeService.startNewDynamicExam(user, category, difficulty);
        return "redirect:/aptitude/exam/" + exam.getId();
    }

    @GetMapping("/aptitude/test/{id}")
    public String takeAptitudeTest(@PathVariable Long id, Model model) {
        User user = userService.getCurrentUser();
        AptitudeTest test = aptitudeService.getTestById(id).orElse(null);
        String category = test != null ? test.getCategory() : "Mixed Aptitude Test";
        String difficulty = test != null ? test.getDifficulty() : "Medium";
        AptitudeResult exam = aptitudeService.startNewDynamicExam(user, category, difficulty);
        return "redirect:/aptitude/exam/" + exam.getId();
    }

    @GetMapping("/aptitude/exam/{id}")
    public String takeDynamicExam(@PathVariable Long id, Model model) {
        User user = userService.getCurrentUser();
        AptitudeResult exam = aptitudeService.getExamById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + id));

        // Security check: only the exam creator can access the examination
        if (user != null && exam.getUser() != null && !exam.getUser().getId().equals(user.getId())) {
            return "redirect:/aptitude";
        }

        if ("COMPLETED".equalsIgnoreCase(exam.getStatus())) {
            return "redirect:/aptitude/result/" + id;
        }

        List<AptitudeQuestion> questions = aptitudeService.getExamQuestions(exam);
        model.addAttribute("exam", exam);
        model.addAttribute("questions", questions);
        return "aptitude-test";
    }

    @GetMapping("/aptitude/result/{id}")
    public String aptitudeResult(@PathVariable Long id, Model model) {
        User user = userService.getCurrentUser();
        AptitudeResultDto result = aptitudeService.getExamResultDetails(id, user);
        model.addAttribute("result", result);
        return "aptitude-result";
    }

    @GetMapping("/aptitude/history")
    public String aptitudeHistory(Model model) {
        User user = userService.getCurrentUser();
        if (user != null) {
            model.addAttribute("history", aptitudeService.getUserResults(user.getId()));
        }
        return "aptitude-history";
    }

    @GetMapping("/mock-interview")
    public String mockInterviewHub(Model model) {
        User user = userService.getCurrentUser();
        if (user != null) {
            model.addAttribute("userInterviews", mockInterviewService.getUserInterviews(user.getId()));
        }
        model.addAttribute("companies", companyService.getAllCompanies());
        return "mock-interview";
    }

    @GetMapping("/mock-interview/{id}")
    public String activeMockInterview(@PathVariable Long id, Model model) {
        User currentUser = userService.getCurrentUser();
        Optional<MockInterview> opt = mockInterviewService.getInterviewById(id);

        if (opt.isEmpty()) {
            // Self-healing: If user navigated directly or refreshed before session created, load or create a valid session
            if (currentUser != null) {
                List<MockInterview> userInterviews = mockInterviewService.getUserInterviews(currentUser.getId());
                if (!userInterviews.isEmpty()) {
                    return "redirect:/mock-interview/" + userInterviews.get(0).getId();
                } else {
                    MockInterview newInterview = mockInterviewService.createMockInterview("Microsoft", "Technical", "Medium", 20, "voice", currentUser);
                    return "redirect:/mock-interview/" + newInterview.getId();
                }
            }
            return "redirect:/mock-interview";
        }

        MockInterview interview = opt.get();
        if (currentUser != null && interview.getUser() != null && !interview.getUser().getId().equals(currentUser.getId())) {
            // Prevent unauthorized cross-user session access
            return "redirect:/mock-interview";
        }

        model.addAttribute("interview", interview);
        return "mock-interview-room";
    }

    @GetMapping("/paper-generator")
    public String paperGenerator(Model model) {
        User user = userService.getCurrentUser();
        List<AcademicPaper> recentPapers = academicPaperService.getVisiblePapersForUser(user);
        model.addAttribute("paperForm", new PaperGenerationDto());
        model.addAttribute("recentPapers", recentPapers.stream().limit(5).toList());
        return "paper-generator";
    }

    @GetMapping("/paper-preview/{id}")
    public String paperPreview(@PathVariable Long id, Model model) {
        User currentUser = userService.getCurrentUser();
        if (currentUser != null && !academicPaperService.canUserAccessPaper(id, currentUser)) {
            return "redirect:/my-papers?unavailable=true";
        }
        model.addAttribute("paper", academicPaperService.getPaperResponseDtoById(id));
        return "paper-preview";
    }

    @GetMapping({"/my-papers", "/saved-papers", "/paper-history"})
    public String myPapers(Model model) {
        User currentUser = userService.getCurrentUser();
        List<AcademicPaper> papers = academicPaperService.getVisiblePapersForUser(currentUser);
        model.addAttribute("papers", papers);
        model.addAttribute("currentUserId", currentUser != null ? currentUser.getId() : null);
        model.addAttribute("isAdminUser", isAdminUser(currentUser));
        return "saved-papers";
    }


    @GetMapping("/progress")
    public String progress(Model model) {
        User user = userService.getCurrentUser();
        if (user != null) {
            ProgressSummaryDto progress = analyticsService.getStudentProgressSummary(user.getId());
            model.addAttribute("progress", progress);
            model.addAttribute("user", user);
        }
        return "progress";
    }

    @GetMapping("/account")
    public String account(@RequestParam(required = false, defaultValue = "profile") String tab,
                          Model model,
                          HttpSession session) {
        User user = userService.getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }
        if (isAdminUser(user)) {
            return "redirect:/admin/account";
        }

        String normalizedTab = normalizeAccountTab(tab);
        if (!model.containsAttribute("activeTab")) {
            model.addAttribute("activeTab", normalizedTab);
        }

        String pendingNewEmail = session != null ? (String) session.getAttribute("pendingNewEmail") : null;

        if (!model.containsAttribute("profileForm")) {
            model.addAttribute("profileForm", AccountProfileDto.builder()
                    .fullName(user.getFullName())
                    .college(user.getCollege())
                    .degree(user.getDegree())
                    .graduationYear(user.getGraduationYear())
                    .targetRole(user.getTargetRole())
                    .bio(user.getBio())
                    .githubUrl(user.getGithubUrl())
                    .linkedinUrl(user.getLinkedinUrl())
                    .build());
        }
        if (!model.containsAttribute("preferencesForm")) {
            model.addAttribute("preferencesForm", AccountPreferencesDto.builder()
                    .preferredLanguage(user.getPreferredLanguage() != null ? user.getPreferredLanguage() : "Java")
                    .dailyProblemGoal(user.getDailyProblemGoal() != null ? user.getDailyProblemGoal() : 2)
                    .defaultDifficulty(user.getDefaultDifficulty() != null ? user.getDefaultDifficulty() : "Medium")
                    .emailNotifications(!Boolean.FALSE.equals(user.getEmailNotifications()))
                    .portfolioPublic(!Boolean.FALSE.equals(user.getPortfolioPublic()))
                    .build());
        }
        if (!model.containsAttribute("passwordForm")) {
            model.addAttribute("passwordForm", new ChangePasswordDto());
        }
        if (!model.containsAttribute("emailForm")) {
            model.addAttribute("emailForm", ChangeEmailDto.builder()
                    .newEmail(pendingNewEmail)
                    .build());
        }

        model.addAttribute("user", user);
        model.addAttribute("progress", analyticsService.getStudentProgressSummary(user.getId()));
        model.addAttribute("recentActivities", activityService.getRecentActivities(user.getId()));
        model.addAttribute("pendingNewEmail", pendingNewEmail);
        model.addAttribute("mailConfigured", emailService.isMailConfigured());
        return "account";
    }

    @PostMapping("/account/profile")
    public String updateAccountProfile(@Valid @ModelAttribute("profileForm") AccountProfileDto profileForm,
                                       BindingResult bindingResult,
                                       RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (isAdminUser(currentUser)) {
            return "redirect:/admin/account";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", extractFirstBindingError(bindingResult));
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.profileForm", bindingResult);
            redirectAttributes.addFlashAttribute("profileForm", profileForm);
            return "redirect:/account?tab=profile";
        }
        try {
            userService.updateStudentProfile(currentUser.getId(), profileForm);
            redirectAttributes.addFlashAttribute("successMessage", "Profile information updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("profileForm", profileForm);
        }
        return "redirect:/account?tab=profile";
    }

    @PostMapping("/account/preferences")
    public String updateAccountPreferences(@Valid @ModelAttribute("preferencesForm") AccountPreferencesDto preferencesForm,
                                           BindingResult bindingResult,
                                           RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (isAdminUser(currentUser)) {
            return "redirect:/admin/account";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", extractFirstBindingError(bindingResult));
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.preferencesForm", bindingResult);
            redirectAttributes.addFlashAttribute("preferencesForm", preferencesForm);
            return "redirect:/account?tab=preferences";
        }
        try {
            userService.updateStudentPreferences(currentUser.getId(), preferencesForm);
            redirectAttributes.addFlashAttribute("successMessage", "Study goals and coding preferences saved.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("preferencesForm", preferencesForm);
        }
        return "redirect:/account?tab=preferences";
    }

    @PostMapping("/account/password")
    public String changeAccountPassword(@Valid @ModelAttribute("passwordForm") ChangePasswordDto passwordForm,
                                        BindingResult bindingResult,
                                        RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (isAdminUser(currentUser)) {
            return "redirect:/admin/account";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", extractFirstBindingError(bindingResult));
            return "redirect:/account?tab=security";
        }
        try {
            userService.changePassword(currentUser.getId(),
                    passwordForm.getCurrentPassword(),
                    passwordForm.getNewPassword(),
                    passwordForm.getConfirmPassword());
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account?tab=security";
    }

    @PostMapping("/account/email/request")
    public String requestEmailChange(@Valid @ModelAttribute("emailForm") ChangeEmailDto emailForm,
                                     BindingResult bindingResult,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (isAdminUser(currentUser)) {
            return "redirect:/admin/account";
        }
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", extractFirstBindingError(bindingResult));
            emailForm.setCurrentPassword(null);
            redirectAttributes.addFlashAttribute("emailForm", emailForm);
            return "redirect:/account?tab=security";
        }
        try {
            EmailSendResult result = userService.initiateEmailChange(
                    currentUser.getId(), emailForm.getNewEmail(), emailForm.getCurrentPassword());
            if (result.sent()) {
                String cleanNewEmail = emailForm.getNewEmail().trim().toLowerCase();
                if (session != null) {
                    session.setAttribute("pendingNewEmail", cleanNewEmail);
                }
                redirectAttributes.addFlashAttribute("successMessage",
                        "A 6-digit verification code has been sent to " + cleanNewEmail + ". Enter it below to confirm your new email.");
            } else {
                String failureMsg = result.failureMessage() != null && !result.failureMessage().isBlank()
                        ? result.failureMessage()
                        : "Unable to dispatch verification code to that email address right now.";
                redirectAttributes.addFlashAttribute("errorMessage", failureMsg);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account?tab=security";
    }

    @PostMapping("/account/email/verify")
    public String verifyEmailChange(@RequestParam(required = false) String newEmail,
                                    @RequestParam String otp,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (isAdminUser(currentUser)) {
            return "redirect:/admin/account";
        }
        String sessionEmail = session != null ? (String) session.getAttribute("pendingNewEmail") : null;
        String targetEmail = (sessionEmail != null && !sessionEmail.isBlank()) ? sessionEmail : newEmail;
        if (targetEmail == null || targetEmail.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No pending email change request found. Please request a new code.");
            return "redirect:/account?tab=security";
        }
        try {
            OtpValidationResult result = userService.confirmEmailChange(currentUser.getId(), targetEmail, otp);
            if (result.isSuccess()) {
                if (session != null) {
                    session.removeAttribute("pendingNewEmail");
                }
                redirectAttributes.addFlashAttribute("successMessage",
                        "Your email address has been verified and updated to " + targetEmail.trim().toLowerCase() + ".");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", result.getMessage());
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/account?tab=security";
    }

    @PostMapping("/account/email/cancel")
    public String cancelPendingEmailChange(HttpSession session, RedirectAttributes redirectAttributes) {
        if (session != null) {
            session.removeAttribute("pendingNewEmail");
        }
        redirectAttributes.addFlashAttribute("successMessage", "Pending email change canceled.");
        return "redirect:/account?tab=security";
    }

    @PostMapping("/account/delete")
    public String deleteOwnAccount(@RequestParam(required = false, defaultValue = "") String currentPassword,
                                   @RequestParam(required = false, defaultValue = "") String confirmationText,
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        try {
            userService.deleteOwnStudentAccount(currentUser.getId(), currentPassword, confirmationText);
            new SecurityContextLogoutHandler().logout(
                    request, response, SecurityContextHolder.getContext().getAuthentication());
            return "redirect:/login?accountDeleted=true";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/account?tab=danger";
        }
    }

    @PostMapping("/account/update")
    public String updateAccount(@RequestParam String fullName,
                                @RequestParam(required = false) String college,
                                @RequestParam(required = false) String degree,
                                @RequestParam(required = false) Integer graduationYear,
                                @RequestParam(required = false) String preferredLanguage,
                                RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }
        User updated = User.builder()
                .fullName(fullName != null ? fullName.trim() : currentUser.getFullName())
                .college(college != null ? college.trim() : currentUser.getCollege())
                .degree(degree != null ? degree.trim() : currentUser.getDegree())
                .graduationYear(graduationYear)
                .preferredLanguage(preferredLanguage != null ? preferredLanguage : currentUser.getPreferredLanguage())
                .build();
        userService.updateUserProfile(currentUser.getId(), updated);
        redirectAttributes.addFlashAttribute("successMessage", "Account settings updated successfully.");
        return "redirect:/account";
    }

    private String normalizeAccountTab(String tab) {
        if (tab == null) return "profile";
        return switch (tab.trim().toLowerCase()) {
            case "preferences", "security", "danger" -> tab.trim().toLowerCase();
            default -> "profile";
        };
    }

    private String extractFirstBindingError(BindingResult bindingResult) {
        if (bindingResult.hasFieldErrors() && bindingResult.getFieldError() != null) {
            return bindingResult.getFieldError().getDefaultMessage();
        }
        if (bindingResult.hasGlobalErrors() && bindingResult.getGlobalError() != null) {
            return bindingResult.getGlobalError().getDefaultMessage();
        }
        return "Please review the highlighted fields and try again.";
    }

    @GetMapping("/portfolio")
    public String portfolio() {
        return "redirect:/progress";
    }

    @GetMapping("/portfolio/{username}")
    public String publicPortfolio(@PathVariable String username) {
        return "redirect:/progress";
    }

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "privacy-policy";
    }

    @GetMapping("/terms")
    public String terms() {
        return "terms";
    }

    @GetMapping("/help")
    public String help() {
        return "help";
    }

    @GetMapping("/faq")
    public String faq() {
        return "faq";
    }
}
