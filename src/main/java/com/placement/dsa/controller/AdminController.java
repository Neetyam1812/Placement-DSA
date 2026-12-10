package com.placement.dsa.controller;

import com.placement.dsa.entity.Company;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ProblemService problemService;
    private final CompanyService companyService;
    private final AcademicPaperService paperService;
    private final AptitudeService aptitudeService;

    public AdminController(AdminService adminService,
                           UserService userService,
                           ProblemService problemService,
                           CompanyService companyService,
                           AcademicPaperService paperService,
                           AptitudeService aptitudeService) {
        this.adminService = adminService;
        this.userService = userService;
        this.problemService = problemService;
        this.companyService = companyService;
        this.paperService = paperService;
        this.aptitudeService = aptitudeService;
    }

    @GetMapping({"", "/dashboard"})
    public String adminDashboard(Model model) {
        model.addAttribute("stats", adminService.getPlatformStatistics());
        model.addAttribute("recentUsers", userService.getAllUsers().stream().limit(5).toList());
        model.addAttribute("recentProblems", problemService.getAllProblems().stream().limit(5).toList());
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
        model.addAttribute("questionsCount", aptitudeService.getAllQuestions().size());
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
}
