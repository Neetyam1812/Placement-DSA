package com.placement.dsa.controller;

import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.TokenType;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.EmailSendResult;
import com.placement.dsa.service.EmailService;
import com.placement.dsa.service.OtpService;
import com.placement.dsa.service.OtpValidationResult;
import com.placement.dsa.service.SystemSettingService;
import com.placement.dsa.service.UserService;
import jakarta.validation.Valid;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
public class AuthController {

    private final UserService userService;
    private final OtpService otpService;
    private final EmailService emailService;
    private final SystemSettingService systemSettingService;

    public AuthController(UserService userService,
                          OtpService otpService,
                          EmailService emailService,
                          @Nullable SystemSettingService systemSettingService) {
        this.userService = userService;
        this.otpService = otpService;
        this.emailService = emailService;
        this.systemSettingService = systemSettingService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new UserRegistrationDto());
        }
        boolean regEnabled = systemSettingService == null || systemSettingService.isRegistrationEnabled();
        boolean requireVerify = systemSettingService == null || systemSettingService.isEmailVerificationRequired();
        model.addAttribute("registrationEnabled", regEnabled);
        model.addAttribute("requireEmailVerification", requireVerify);
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto registrationDto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        boolean regEnabled = systemSettingService == null || systemSettingService.isRegistrationEnabled();
        boolean requireVerify = systemSettingService == null || systemSettingService.isEmailVerificationRequired();
        model.addAttribute("registrationEnabled", regEnabled);
        model.addAttribute("requireEmailVerification", requireVerify);

        if (!regEnabled) {
            registrationDto.setPassword(null);
            registrationDto.setConfirmPassword(null);
            model.addAttribute("error", "New student registrations are currently paused by an administrator.");
            return "auth/register";
        }

        if (result.hasErrors()) {
            registrationDto.setPassword(null);
            registrationDto.setConfirmPassword(null);
            return "auth/register";
        }

        try {
            User user = userService.registerUser(registrationDto);
            if (!requireVerify) {
                return "redirect:/login?registered=true";
            }
            EmailSendResult sendResult = userService.sendVerificationOtpWithResult(user.getEmail());
            if (!sendResult.sent() && sendResult.failureMessage() != null) {
                redirectAttributes.addFlashAttribute("deliveryError", sendResult.failureMessage());
            }
            String encodedEmail = URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8);
            return "redirect:/verify-email?email=" + encodedEmail + "&sent=" + sendResult.sent();
        } catch (IllegalArgumentException e) {
            registrationDto.setPassword(null);
            registrationDto.setConfirmPassword(null);
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/verify-email")
    public String verifyEmailPage(@RequestParam(required = false) String email,
                                  @RequestParam(required = false) String sent,
                                  @RequestParam(required = false) String resend,
                                  Model model) {
        String rawIdentifier = email != null ? email.trim() : "";
        String cleanEmail = rawIdentifier.toLowerCase();
        if (!rawIdentifier.isEmpty() && !rawIdentifier.contains("@")) {
            cleanEmail = userService.findByUsername(rawIdentifier)
                    .map(User::getEmail)
                    .orElse(cleanEmail);
        }
        model.addAttribute("email", cleanEmail);
        model.addAttribute("sent", "true".equalsIgnoreCase(sent));
        model.addAttribute("resend", "true".equalsIgnoreCase(resend));
        model.addAttribute("cooldownSeconds", otpService.getCooldownRemainingSeconds(cleanEmail, TokenType.EMAIL_VERIFICATION));
        model.addAttribute("expirySeconds", otpService.getExpiryRemainingSeconds(cleanEmail, TokenType.EMAIL_VERIFICATION));
        return "auth/verify-email";
    }

    @PostMapping("/verify-email")
    public String verifyEmailSubmit(@RequestParam String email,
                                    @RequestParam String otp,
                                    Model model) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        OtpValidationResult result = userService.verifyEmailWithResult(cleanEmail, otp);
        if (result.isSuccess()) {
            return "redirect:/login?verified=true";
        } else {
            model.addAttribute("email", cleanEmail);
            model.addAttribute("sent", false);
            model.addAttribute("resend", false);
            model.addAttribute("error", result.getMessage());
            model.addAttribute("cooldownSeconds", otpService.getCooldownRemainingSeconds(cleanEmail, TokenType.EMAIL_VERIFICATION));
            model.addAttribute("expirySeconds", otpService.getExpiryRemainingSeconds(cleanEmail, TokenType.EMAIL_VERIFICATION));
            return "auth/verify-email";
        }
    }

    @GetMapping("/resend-verification-otp")
    public String resendVerificationOtpRedirect(@RequestParam(required = false, defaultValue = "") String email) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (cleanEmail.isEmpty()) {
            return "redirect:/verify-email";
        }
        String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-email?email=" + encodedEmail;
    }

    @PostMapping("/resend-verification-otp")
    public String resendVerificationOtp(@RequestParam(required = false, defaultValue = "") String email,
                                        RedirectAttributes redirectAttributes) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (cleanEmail.isEmpty()) {
            redirectAttributes.addFlashAttribute("deliveryError", "Please enter or register your email address first.");
            return "redirect:/verify-email";
        }
        EmailSendResult result = userService.resendVerificationOtpWithResult(cleanEmail);
        if (!result.sent() && result.failureMessage() != null) {
            redirectAttributes.addFlashAttribute("deliveryError", result.failureMessage());
        }
        String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-email?email=" + encodedEmail + "&resend=true&sent=" + result.sent();
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPasswordSubmit(@RequestParam String email, RedirectAttributes redirectAttributes) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        EmailSendResult result = userService.initiatePasswordResetWithResult(cleanEmail);
        if (!result.mailConfigured()) {
            redirectAttributes.addFlashAttribute("deliveryError",
                    "Email delivery is unavailable: outbound email credentials (BREVO_API_KEY / RESEND_API_KEY over HTTPS, or GMAIL_USERNAME / GMAIL_APP_PASSWORD for SMTP) are not configured on the server.");
        } else if (!result.sent() && result.failureMessage() != null && !result.failureMessage().startsWith("Please wait ")) {
            redirectAttributes.addFlashAttribute("deliveryError", result.failureMessage());
        }
        String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-reset-code?email=" + encodedEmail + "&requested=true&sent=" + result.sent();
    }

    @GetMapping("/resend-reset-otp")
    public String resendResetOtpRedirect(@RequestParam(required = false, defaultValue = "") String email) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (cleanEmail.isEmpty()) {
            return "redirect:/forgot-password";
        }
        String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-reset-code?email=" + encodedEmail;
    }

    @PostMapping("/resend-reset-otp")
    public String resendResetOtp(@RequestParam(required = false, defaultValue = "") String email,
                                 RedirectAttributes redirectAttributes) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (cleanEmail.isEmpty()) {
            return "redirect:/forgot-password";
        }
        EmailSendResult result = userService.initiatePasswordResetWithResult(cleanEmail);
        if (!result.mailConfigured()) {
            redirectAttributes.addFlashAttribute("deliveryError",
                    "Email delivery is unavailable: outbound email credentials (BREVO_API_KEY / RESEND_API_KEY over HTTPS, or GMAIL_USERNAME / GMAIL_APP_PASSWORD for SMTP) are not configured on the server.");
        } else if (!result.sent() && result.failureMessage() != null && !result.failureMessage().startsWith("Please wait ")) {
            redirectAttributes.addFlashAttribute("deliveryError", result.failureMessage());
        }
        String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
        return "redirect:/verify-reset-code?email=" + encodedEmail + "&requested=true&sent=" + result.sent();
    }

    @GetMapping("/verify-reset-code")
    public String verifyResetCodePage(@RequestParam(required = false) String email,
                                      @RequestParam(required = false) String sent,
                                      @RequestParam(required = false) String requested,
                                      Model model) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        boolean isRequested = "true".equalsIgnoreCase(requested);
        model.addAttribute("email", cleanEmail);
        model.addAttribute("sent", "true".equalsIgnoreCase(sent));
        model.addAttribute("requested", isRequested);
        model.addAttribute("mailConfigured", emailService.isMailConfigured());
        // Avoid exposing whether an arbitrary email exists via timer length
        model.addAttribute("cooldownSeconds", isRequested ? 60L : 0L);
        model.addAttribute("expirySeconds", isRequested ? 600L : 0L);
        return "auth/verify-reset-code";
    }

    @PostMapping("/verify-reset-code")
    public String verifyResetCodeSubmit(@RequestParam String email,
                                        @RequestParam String otp,
                                        Model model) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        OtpValidationResult result = userService.verifyPasswordResetOtpWithResult(cleanEmail, otp);
        if (result.isSuccess()) {
            String resetToken = otpService.createResetAuthorizationToken(cleanEmail);
            String encodedEmail = URLEncoder.encode(cleanEmail, StandardCharsets.UTF_8);
            String encodedToken = URLEncoder.encode(resetToken, StandardCharsets.UTF_8);
            return "redirect:/reset-password?email=" + encodedEmail + "&token=" + encodedToken;
        } else {
            model.addAttribute("email", cleanEmail);
            model.addAttribute("sent", false);
            model.addAttribute("requested", false);
            model.addAttribute("mailConfigured", emailService.isMailConfigured());
            model.addAttribute("error", result.getMessage());
            model.addAttribute("cooldownSeconds", otpService.getCooldownRemainingSeconds(cleanEmail, TokenType.PASSWORD_RESET));
            model.addAttribute("expirySeconds", otpService.getExpiryRemainingSeconds(cleanEmail, TokenType.PASSWORD_RESET));
            return "auth/verify-reset-code";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String email,
                                    @RequestParam String token,
                                    Model model) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (!otpService.isValidResetToken(cleanEmail, token)) {
            return "redirect:/forgot-password?invalidToken=true";
        }
        model.addAttribute("email", cleanEmail);
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPasswordSubmit(@RequestParam String email,
                                      @RequestParam String token,
                                      @RequestParam String newPassword,
                                      @RequestParam String confirmPassword,
                                      Model model) {
        String cleanEmail = email != null ? email.trim().toLowerCase() : "";
        if (!otpService.isValidResetToken(cleanEmail, token)) {
            return "redirect:/forgot-password?invalidToken=true";
        }

        if (newPassword == null || newPassword.length() < 6) {
            model.addAttribute("email", cleanEmail);
            model.addAttribute("token", token);
            model.addAttribute("error", "Password must be at least 6 characters long.");
            return "auth/reset-password";
        }

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("email", cleanEmail);
            model.addAttribute("token", token);
            model.addAttribute("error", "Passwords do not match.");
            return "auth/reset-password";
        }

        boolean reset = userService.resetPasswordWithToken(cleanEmail, token, newPassword);
        if (reset) {
            return "redirect:/login?resetSuccess=true";
        } else {
            model.addAttribute("email", cleanEmail);
            model.addAttribute("token", token);
            model.addAttribute("error", "Unable to reset password. Your session may have expired — please request a new code.");
            return "auth/reset-password";
        }
    }
}
