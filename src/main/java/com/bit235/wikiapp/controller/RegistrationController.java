package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Public registration page: creates a community member account (role MEMBER).
 * Administrator accounts are created separately in the admin console.
 */
@Controller
public class RegistrationController {

    private final AuthService authService;

    public RegistrationController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String registerPage(HttpServletRequest request, Model model) {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AuthService.SESSION_USERNAME) != null) {
            return "redirect:/home";
        }
        model.addAttribute("pageTitle", "MP Wiki - Create account");
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam("username") String username,
                           @RequestParam("password") String password,
                           @RequestParam("confirmPassword") String confirmPassword,
                           Model model) {
        try {
            authService.registerMember(username, password, confirmPassword);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException exception) {
            // Server-side validation failed: show the form again with the message.
            model.addAttribute("pageTitle", "MP Wiki - Create account");
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
    }
}