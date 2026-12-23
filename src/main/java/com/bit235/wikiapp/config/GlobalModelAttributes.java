package com.bit235.wikiapp.config;

import com.bit235.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds the signed-in user's name and role flags to every view, so the shared
 * navigation fragment can show the correct links (Admin / Users / Add Admin
 * for administrators, Sign In / Register for guests).
 */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public void addSessionAttributes(Model model, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object username = session == null ? null : session.getAttribute(AuthService.SESSION_USERNAME);
        Object role = session == null ? null : session.getAttribute(AuthService.SESSION_ROLE);
        model.addAttribute("currentUser", username);
        model.addAttribute("isAdmin", AuthService.ROLE_ADMIN.equals(role));
    }
}