package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Public pages that do not belong to a specific section: the root redirect,
 * the home page with recent article previews, and the forbidden page.
 */
@Controller
public class HomeController {

    private static final int RECENT_ARTICLE_LIMIT = 3;

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /**
     * Root URL. Signed-in visitors land on the home page, guests on the login page
     * (matching the guide where http://localhost:8080 shows the login screen).
     */
    @GetMapping("/")
    public String index(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        boolean signedIn = session != null && session.getAttribute(AuthService.SESSION_USERNAME) != null;
        return signedIn ? "redirect:/home" : "redirect:/login";
    }

    /**
     * Home page with a preview (title, category, first ~140 characters) of the
     * most recent articles. Guests may read it too; only the welcome message differs.
     */
    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("pageTitle", "MP Wiki - Home");
        model.addAttribute("recentArticles", articleService.getRecentArticles(RECENT_ARTICLE_LIMIT));
        return "home";
    }

    /** Shown when a signed-in member tries to open an admin-only URL. */
    @GetMapping("/forbidden")
    public String forbidden(Model model) {
        model.addAttribute("pageTitle", "Access denied - MP Wiki");
        return "forbidden";
    }
}