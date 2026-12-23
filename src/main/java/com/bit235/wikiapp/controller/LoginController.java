package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.AuthService;
import com.bit235.wikiapp.service.AuthService.AuthenticatedAccount;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Login and logout. A successful login stores the username and role in the
 * HTTP session so the admin stays signed in while moving between pages.
 */
@Controller
public class LoginController {

    /** "Remember me" keeps the session cookie for 7 days. */
    private static final int REMEMBER_ME_SECONDS = 7 * 24 * 60 * 60;

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    /** Shows the login form. A signed-in user is sent straight to the home page. */
    @GetMapping("/login")
    public String loginPage(HttpServletRequest request,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "registered", required = false) String registered,
                            Model model) {
        if (isSignedIn(request)) {
            return "redirect:/home";
        }
        model.addAttribute("pageTitle", "MP Wiki - Login");

        // Message set by the admin interceptor when a guest tried to open /admin.
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object notice = session.getAttribute(AuthService.SESSION_NOTICE);
            if (notice != null) {
                model.addAttribute("notice", notice);
                session.removeAttribute(AuthService.SESSION_NOTICE);
            }
        }
        if (logout != null) {
            model.addAttribute("notice", "You have been logged out.");
        }
        if (registered != null) {
            model.addAttribute("notice", "Your account has been created. You can sign in now.");
        }
        return "login";
    }

    /**
     * Checks the submitted username and password against the stored password hash.
     * On success the account is stored in the session; otherwise the login-error page is shown.
     */
    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        @RequestParam(value = "rememberMe", required = false) String rememberMe,
                        HttpServletRequest request,
                        HttpServletResponse response,
                        Model model) {
        Optional<AuthenticatedAccount> result = authService.authenticate(username, password);
        if (result.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            model.addAttribute("pageTitle", "MP Wiki - Login");
            model.addAttribute("enteredUsername", username);
            model.addAttribute("errorMessage", "Invalid username or password. Please check your details and try again.");
            return "login-error";
        }

        AuthenticatedAccount account = result.get();
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthService.SESSION_USERNAME, account.username());
        session.setAttribute(AuthService.SESSION_ROLE, account.role());

        if (rememberMe != null) {
            // Extend the session cookie lifetime so the browser remembers the login.
            Cookie sessionCookie = new Cookie("JSESSIONID", session.getId());
            sessionCookie.setMaxAge(REMEMBER_ME_SECONDS);
            sessionCookie.setHttpOnly(true);
            sessionCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            response.addCookie(sessionCookie);
        }
        return "redirect:/home";
    }

    /** Logs out by invalidating the session (all login attributes are removed). */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?logout";
    }

    private boolean isSignedIn(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute(AuthService.SESSION_USERNAME) != null;
    }
}