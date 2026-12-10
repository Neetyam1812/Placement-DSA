package com.placement.dsa.controller;

import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.AdminProfileDto;
import com.placement.dsa.dto.ChangePasswordDto;
import com.placement.dsa.dto.PlatformSettingsDto;
import com.placement.dsa.entity.Company;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.*;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.sql.DataSource;
import java.security.Principal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ProblemService problemService;
    private final CompanyService companyService;
    private final AcademicPaperService paperService;
    private final AptitudeService aptitudeService;
    private final SystemSettingService systemSettingService;
    private final ActivityService activityService;
    private final EmailService emailService;
    private final AIService aiService;
    private final DataSource dataSource;
    private final Environment environment;
    private volatile String cachedDbEngine;
    private volatile String cachedDbHostSanitized;

    public AdminController(AdminService adminService,
                           UserService userService,
                           ProblemService problemService,
                           CompanyService companyService,
                           AcademicPaperService paperService,
                           AptitudeService aptitudeService,
                           SystemSettingService systemSettingService,
                           ActivityService activityService,
                           EmailService emailService,
                           AIService aiService,
                           DataSource dataSource,
                           Environment environment) {
        this.adminService = adminService;
        this.userService = userService;
        this.problemService = problemService;
        this.companyService = companyService;
        this.paperService = paperService;
        this.aptitudeService = aptitudeService;
        this.systemSettingService = systemSettingService;
        this.activityService = activityService;
        this.emailService = emailService;
        this.aiService = aiService;
        this.dataSource = dataSource;
        this.environment = environment;
    }

    @GetMapping({"", "/dashboard"})
    public String adminDashboard(Model model) {
        model.addAttribute("stats", adminService.getPlatformStatistics());
        model.addAttribute("recentUsers", userService.getRecentUsers(5));
        model.addAttribute("recentProblems", problemService.getRecentProblems(5));
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String verificationStatus,
            @RequestParam(required = false) String accountStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        java.util.List<com.placement.dsa.entity.User> filteredUsers = userService.searchAndFilterUsers(search, verificationStatus, accountStatus);
        int totalUsers = filteredUsers.size();
        int pageSize = Math.max(1, size);
        int totalPages = (int) Math.ceil((double) totalUsers / pageSize);
        if (totalPages == 0) totalPages = 1;
        int currentPage = Math.min(Math.max(1, page), totalPages);
        int fromIndex = (currentPage - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalUsers);
        java.util.List<com.placement.dsa.entity.User> pagedUsers = fromIndex < totalUsers ? filteredUsers.subList(fromIndex, toIndex) : java.util.List.of();

        model.addAttribute("users", pagedUsers);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("fromIndex", totalUsers > 0 ? fromIndex + 1 : 0);
        model.addAttribute("toIndex", toIndex);
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("verificationStatus", verificationStatus != null ? verificationStatus : "ALL");
        model.addAttribute("accountStatus", accountStatus != null ? accountStatus : "ALL");
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            userService.toggleUserStatus(id);
            return "redirect:/admin/users?updated=true";
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/users";
        }
    }

    @PostMapping("/users/{id}/verify-email")
    public String manualVerifyUser(@PathVariable Long id) {
        userService.manualVerifyUser(id);
        return "redirect:/admin/users?verified=true";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteStudentUser(@PathVariable Long id, java.security.Principal principal, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            String adminUsername = principal != null ? principal.getName() : "admin";
            userService.deleteStudentAccount(id, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "Student account was successfully deleted.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to delete student account: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/problems")
    public String manageProblems(Model model) {
        model.addAttribute("problems", problemService.getAllProblems());
        model.addAttribute("newProblem", new DailyProblem());
        return "admin/problems";
    }

    @PostMapping("/problems/save")
    public String saveProblem(@ModelAttribute DailyProblem problem,
                              @RequestParam(defaultValue = "true") boolean published,
                              org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        problem.setPublished(published);
        problemService.createOrUpdateProblem(problem);
        redirectAttributes.addFlashAttribute("successMessage",
                published ? "Problem saved and published to students." : "Problem saved as Draft (admin-only).");
        return "redirect:/admin/problems?saved=true";
    }

    @PostMapping("/problems/{id}/toggle-publish")
    public String toggleProblemPublish(@PathVariable Long id,
                                       org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        DailyProblem updated = problemService.togglePublishStatus(id);
        redirectAttributes.addFlashAttribute("successMessage",
                updated.isPublished() ? "Problem published to students." : "Problem moved to Draft.");
        return "redirect:/admin/problems?toggled=true";
    }

    @PostMapping("/problems/{id}/delete")
    public String deleteProblem(@PathVariable Long id) {
        problemService.deleteProblem(id);
        return "redirect:/admin/problems?deleted=true";
    }

    @GetMapping("/companies")
    public String manageCompanies(Model model) {
        model.addAttribute("companies", companyService.getAllCompanies());
        model.addAttribute("newCompany", new Company());
        return "admin/companies";
    }

    @PostMapping("/companies/save")
    public String saveCompany(@ModelAttribute Company company) {
        companyService.createOrUpdateCompany(company);
        return "redirect:/admin/companies?saved=true";
    }

    @PostMapping("/companies/{id}/delete")
    public String deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return "redirect:/admin/companies?deleted=true";
    }

    @GetMapping("/aptitude")
    public String manageAptitude(Model model) {
        model.addAttribute("tests", aptitudeService.getAllTests());
        model.addAttribute("questionsCount", aptitudeService.countAllQuestions());
        return "admin/aptitude";
    }

    @PostMapping("/aptitude/questions/save")
    public String saveAptitudeQuestion(@RequestParam String question,
                                       @RequestParam String optionA,
                                       @RequestParam String optionB,
                                       @RequestParam String optionC,
                                       @RequestParam String optionD,
                                       @RequestParam String correctOption,
                                       @RequestParam String category,
                                       @RequestParam(defaultValue = "Medium") String difficulty,
                                       @RequestParam(required = false) String subTopic,
                                       @RequestParam(required = false) String explanation,
                                       org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        com.placement.dsa.entity.AptitudeQuestion q = com.placement.dsa.entity.AptitudeQuestion.builder()
                .question(question)
                .optionA(optionA)
                .optionB(optionB)
                .optionC(optionC)
                .optionD(optionD)
                .correctOption(correctOption)
                .category(category)
                .difficulty(difficulty)
                .subTopic(subTopic != null && !subTopic.isBlank() ? subTopic.trim() : category)
                .explanation(explanation)
                .provenance("MANUALLY_CREATED")
                .validationStatus("VALIDATED")
                .build();
        aptitudeService.saveQuestion(q);
        redirectAttributes.addFlashAttribute("successMessage", "Aptitude question saved and active for student tests.");
        return "redirect:/admin/aptitude?saved=true";
    }

    @GetMapping("/papers")
    public String managePapers(Model model) {
        model.addAttribute("papers", paperService.getAllPapers());
        return "admin/papers";
    }

    @PostMapping("/papers/create")
    public String createAdminPaper(@RequestParam String subject,
                                   @RequestParam String topic,
                                   @RequestParam(defaultValue = "Undergraduate") String academicLevel,
                                   @RequestParam(defaultValue = "Medium") String difficulty,
                                   @RequestParam(defaultValue = "Mock Exam") String paperType,
                                   @RequestParam(defaultValue = "10") Integer questionCount,
                                   @RequestParam(defaultValue = "50") Integer totalMarks,
                                   @RequestParam(defaultValue = "60") Integer durationMinutes,
                                   @RequestParam(defaultValue = "true") boolean published,
                                   @RequestParam(required = false) String assignedToEmail,
                                   java.security.Principal principal,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        com.placement.dsa.entity.User admin = principal != null
                ? userService.findByUsername(principal.getName()).orElseGet(userService::getCurrentUser)
                : userService.getCurrentUser();
        com.placement.dsa.dto.PaperGenerationDto req = com.placement.dsa.dto.PaperGenerationDto.builder()
                .subject(subject)
                .topic(topic)
                .academicLevel(academicLevel)
                .difficulty(difficulty)
                .paperType(paperType)
                .questionCount(Math.min(50, Math.max(5, questionCount)))
                .totalMarks(totalMarks)
                .durationMinutes(durationMinutes)
                .build();
        paperService.createAdminPaper(req, admin, published, assignedToEmail);
        redirectAttributes.addFlashAttribute("successMessage",
                published ? "Test paper created and published to students." : "Test paper saved as Draft.");
        return "redirect:/admin/papers?created=true";
    }

    @PostMapping("/papers/{id}/toggle-publish")
    public String togglePaperPublish(@PathVariable Long id,
                                     org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        com.placement.dsa.entity.AcademicPaper updated = paperService.togglePublishStatus(id);
        redirectAttributes.addFlashAttribute("successMessage",
                updated.isPublished() ? "Paper published to students." : "Paper moved to Draft.");
        return "redirect:/admin/papers?toggled=true";
    }

    @PostMapping("/papers/{id}/delete")
    public String deletePaper(@PathVariable Long id) {
        paperService.deletePaper(id);
        return "redirect:/admin/papers?deleted=true";
    }

    // ── Admin Own Account Management ──────────────────────────────────────

    @GetMapping("/account")
    public String adminAccount(Principal principal, Model model) {
        User admin = resolveAdminUser(principal);
        if (admin == null) {
            return "redirect:/login";
        }
        if (!model.containsAttribute("adminProfileForm")) {
            model.addAttribute("adminProfileForm", AdminProfileDto.builder()
                    .fullName(admin.getFullName())
                    .designation(admin.getDesignation())
                    .bio(admin.getBio())
                    .build());
        }
        if (!model.containsAttribute("adminPasswordForm")) {
            model.addAttribute("adminPasswordForm", new ChangePasswordDto());
        }
        model.addAttribute("admin", admin);
        model.addAttribute("activeAdminCount", userService.countActiveAdmins());
        model.addAttribute("recentActivities", activityService.getRecentActivities(admin.getId()));
        return "admin/account";
    }

    @PostMapping("/account/profile")
    public String updateAdminProfile(@Valid @ModelAttribute("adminProfileForm") AdminProfileDto form,
                                     BindingResult bindingResult,
                                     Principal principal,
                                     RedirectAttributes redirectAttributes) {
        User admin = resolveAdminUser(principal);
        if (admin == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            String msg = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Please check your profile inputs.";
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            redirectAttributes.addFlashAttribute("adminProfileForm", form);
            return "redirect:/admin/account";
        }
        try {
            userService.updateAdminProfile(admin.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Administrator profile updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("adminProfileForm", form);
        }
        return "redirect:/admin/account";
    }

    @PostMapping("/account/password")
    public String changeAdminPassword(@Valid @ModelAttribute("adminPasswordForm") ChangePasswordDto form,
                                      BindingResult bindingResult,
                                      Principal principal,
                                      RedirectAttributes redirectAttributes) {
        User admin = resolveAdminUser(principal);
        if (admin == null) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            String msg = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Please provide valid password fields.";
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            return "redirect:/admin/account";
        }
        try {
            userService.changePassword(admin.getId(), form.getCurrentPassword(), form.getNewPassword(), form.getConfirmPassword());
            redirectAttributes.addFlashAttribute("successMessage", "Administrator password updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/account";
    }

    // ── Platform Settings & Masked System Diagnostics ─────────────────────

    @GetMapping("/settings")
    public String platformSettings(Principal principal, Model model) {
        User admin = resolveAdminUser(principal);
        if (!model.containsAttribute("settingsForm")) {
            model.addAttribute("settingsForm", systemSettingService.getPlatformSettings());
        }
        model.addAttribute("diagnostics", buildMaskedDiagnostics());
        model.addAttribute("adminEmail", admin != null ? admin.getEmail() : "");
        return "admin/settings";
    }

    @PostMapping("/settings/save")
    public String savePlatformSettings(@Valid @ModelAttribute("settingsForm") PlatformSettingsDto settingsForm,
                                       BindingResult bindingResult,
                                       Principal principal,
                                       RedirectAttributes redirectAttributes) {
        User admin = resolveAdminUser(principal);
        if (bindingResult.hasErrors()) {
            String msg = bindingResult.getFieldError() != null
                    ? bindingResult.getFieldError().getDefaultMessage()
                    : "Please review platform settings inputs.";
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            redirectAttributes.addFlashAttribute("settingsForm", settingsForm);
            return "redirect:/admin/settings";
        }
        String actor = principal != null ? principal.getName() : (admin != null ? admin.getUsername() : "admin");
        systemSettingService.savePlatformSettings(settingsForm, actor);
        if (admin != null) {
            activityService.recordActivity(admin, "SETTINGS_UPDATED",
                    "Updated Platform Settings",
                    "Saved global registration, banner, and AI mode controls.",
                    "bi-sliders", "UPDATED", admin.getId());
        }
        redirectAttributes.addFlashAttribute("successMessage", "Platform settings saved successfully.");
        return "redirect:/admin/settings";
    }

    @PostMapping("/settings/test-email")
    public String sendAdminDiagnosticEmail(Principal principal, RedirectAttributes redirectAttributes) {
        User admin = resolveAdminUser(principal);
        if (admin == null || admin.getEmail() == null || admin.getEmail().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Current administrator email address could not be resolved.");
            return "redirect:/admin/settings";
        }
        EmailSendResult result = emailService.sendTestEmailWithResult(admin.getEmail(), admin.getFullName());
        if (result.sent()) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Test diagnostic email sent successfully to " + admin.getEmail() + ".");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    result.failureMessage() != null ? result.failureMessage()
                            : "SMTP test email could not be delivered.");
        }
        return "redirect:/admin/settings";
    }

    private User resolveAdminUser(Principal principal) {
        User user = userService.getCurrentUser();
        if (user != null) {
            return user;
        }
        if (principal != null && principal.getName() != null) {
            return userService.findByUsername(principal.getName())
                    .or(() -> userService.findByEmail(principal.getName()))
                    .orElse(null);
        }
        return null;
    }

    private Map<String, String> buildMaskedDiagnostics() {
        Map<String, String> diag = new LinkedHashMap<>();
        String[] profiles = environment.getActiveProfiles();
        diag.put("activeProfiles", profiles.length > 0 ? String.join(", ", profiles) : "default");

        String engine = this.cachedDbEngine;
        String host = this.cachedDbHostSanitized;
        if (engine != null && host != null) {
            diag.put("dbEngine", engine);
            diag.put("dbHostSanitized", host);
        } else {
            try (Connection conn = dataSource.getConnection()) {
                DatabaseMetaData meta = conn.getMetaData();
                engine = meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion();
                host = sanitizeJdbcUrl(meta.getURL());
                this.cachedDbEngine = engine;
                this.cachedDbHostSanitized = host;
                diag.put("dbEngine", engine);
                diag.put("dbHostSanitized", host);
            } catch (Exception e) {
                diag.put("dbEngine", "Connection Check Unavailable");
                diag.put("dbHostSanitized", "Error inspecting datasource metadata");
            }
        }

        String schema = environment.getProperty("app.db.schema",
                environment.getProperty("spring.jpa.properties.hibernate.default_schema", "placement_dsa"));
        diag.put("dbSchema", schema);
        String dbPass = environment.getProperty("spring.datasource.password", "");
        diag.put("dbCredentials", (dbPass != null && !dbPass.isEmpty()) ? "Configured (masked)" : "Not Set / Empty");

        String aiConfigured = environment.getProperty("ai.provider", environment.getProperty("AI_PROVIDER", "fallback"));
        diag.put("aiConfiguredProvider", aiConfigured);
        diag.put("aiActiveProvider", aiService.getActiveProviderName());
        boolean hasGeminiKey = hasNonBlankProp("gemini.api.key", "ai.api.key", "GEMINI_API_KEY", "AI_API_KEY");
        boolean hasOpenAiKey = hasNonBlankProp("openai.api.key", "OPENAI_API_KEY");
        diag.put("aiKeyStatus", (hasGeminiKey || hasOpenAiKey) ? "Configured (masked)" : "Not Configured (Fallback Ready)");

        boolean mailOk = emailService.isMailConfigured();
        diag.put("mailConfigured", mailOk ? "Configured" : "Not Configured");
        diag.put("mailTransport", emailService.getMailTransportSummary());
        String maskedSender = emailService.getMaskedSenderEmail();
        diag.put("mailSenderMasked", (maskedSender != null && !maskedSender.isBlank()) ? maskedSender : "Not Set");
        diag.put("mailPasswordStatus", mailOk ? "Configured (masked)" : "Not Set");
        return diag;
    }

    private boolean hasNonBlankProp(String... keys) {
        for (String key : keys) {
            String val = environment.getProperty(key);
            if (val != null && !val.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private String sanitizeJdbcUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "Unknown";
        }
        String noQuery = rawUrl.contains("?") ? rawUrl.substring(0, rawUrl.indexOf('?')) : rawUrl;
        int schemeIdx = noQuery.indexOf("://");
        if (schemeIdx >= 0) {
            int atIdx = noQuery.indexOf('@', schemeIdx + 3);
            if (atIdx >= 0) {
                return noQuery.substring(0, schemeIdx + 3) + noQuery.substring(atIdx + 1);
            }
        }
        return noQuery;
    }
}
