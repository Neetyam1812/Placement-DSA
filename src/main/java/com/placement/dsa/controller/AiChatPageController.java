package com.placement.dsa.controller;

import com.placement.dsa.dto.chat.AssistantStatusDto;
import com.placement.dsa.entity.User;
import com.placement.dsa.service.AiAssistantService;
import com.placement.dsa.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class AiChatPageController {

    private final AiAssistantService assistantService;
    private final UserService userService;

    public AiChatPageController(AiAssistantService assistantService, UserService userService) {
        this.assistantService = assistantService;
        this.userService = userService;
    }

    @GetMapping("/ai-assistant")
    public String aiAssistantPage(Principal principal, Model model) {
        User currentUser = null;
        if (principal != null && principal.getName() != null) {
            currentUser = userService.findByUsername(principal.getName())
                    .or(() -> userService.findByEmail(principal.getName()))
                    .orElse(null);
        }
        if (currentUser == null) {
            currentUser = userService.getCurrentUser();
        }
        if (currentUser == null) {
            return "redirect:/login";
        }
        AssistantStatusDto status = assistantService.getStatus();
        model.addAttribute("user", currentUser);
        model.addAttribute("assistantStatus", status);
        model.addAttribute("conversations", assistantService.listConversations(currentUser.getId()));
        return "ai-assistant";
    }
}
