package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.User;
import com.bit235.wikiapp.service.AdminService;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.AuthService;
import com.bit235.wikiapp.service.CategoryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Admin console (all URLs below /admin).
 *
 * <p>Every request here is first checked by {@code AdminAuthInterceptor}, so a
 * guest is redirected to /login and a non-admin member is redirected to /forbidden.</p>
 *
 * <p>This controller handles the complete CRUD workflow for articles
 * (create, list, edit, delete with confirmation) plus category and account management.</p>
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final AdminService adminService;
    private final AuthService authService;

    public AdminController(ArticleService articleService,
                           CategoryService categoryService,
                           AdminService adminService,
                           AuthService authService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.adminService = adminService;
        this.authService = authService;
    }

    // -----------------------------------------------------------------------
    // Admin dashboard: a table of all articles with Edit / Delete actions
    // -----------------------------------------------------------------------

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Admin - MP Wiki");
        model.addAttribute("articles", articleService.getAllArticles());
        return "admin";
    }

    // -----------------------------------------------------------------------
    // CREATE article
    // -----------------------------------------------------------------------

    @GetMapping("/articles/new")
    public String createArticleForm(Model model) {
        prepareArticleForm(model, "create", null, "", "", "");
        return "article-form";
    }

    @PostMapping("/articles")
    public String createArticle(@RequestParam("title") String title,
                                @RequestParam("content") String content,
                                @RequestParam(value = "categoryId", required = false) String categoryId,
                                @RequestParam(value = "newCategoryName", required = false) String newCategoryName,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            articleService.createArticle(title, content, categoryId, newCategoryName);
            redirectAttributes.addFlashAttribute("message", "Article created successfully.");
            return "redirect:/admin";
        } catch (IllegalArgumentException exception) {
            // Keep the typed values so the user does not have to retype everything.
            prepareArticleForm(model, "create", null, title, content, categoryId);
            model.addAttribute("error", exception.getMessage());
            return "article-form";
        }
    }

    // -----------------------------------------------------------------------
    // UPDATE article
    // -----------------------------------------------------------------------

    @GetMapping("/articles/{id}/edit")
    public String editArticleForm(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Article> article = articleService.getArticleById(id);
        if (article.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "That article could not be found.");
            return "redirect:/admin";
        }
        Article existing = article.get();
        prepareArticleForm(model, "edit", id, existing.getTitle(), existing.getContent(),
                String.valueOf(existing.getCategory().getId()));
        return "article-form";
    }

    @PostMapping("/articles/{id}")
    public String updateArticle(@PathVariable("id") long id,
                                @RequestParam("title") String title,
                                @RequestParam("content") String content,
                                @RequestParam(value = "categoryId", required = false) String categoryId,
                                @RequestParam(value = "newCategoryName", required = false) String newCategoryName,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            articleService.updateArticle(id, title, content, categoryId, newCategoryName);
            redirectAttributes.addFlashAttribute("message", "Article updated successfully.");
            return "redirect:/admin";
        } catch (IllegalArgumentException exception) {
            prepareArticleForm(model, "edit", id, title, content, categoryId);
            model.addAttribute("error", exception.getMessage());
            return "article-form";
        }
    }

    // -----------------------------------------------------------------------
    // DELETE article: list -> confirmation page -> delete
    // -----------------------------------------------------------------------

    @GetMapping("/articles/delete")
    public String deleteArticlesPage(Model model) {
        model.addAttribute("pageTitle", "Delete articles - MP Wiki");
        model.addAttribute("articles", articleService.getAllArticles());
        return "delete-articles";
    }

    @GetMapping("/articles/{id}/delete")
    public String confirmDeleteArticle(@PathVariable("id") long id, Model model,
                                       RedirectAttributes redirectAttributes) {
        Optional<Article> article = articleService.getArticleById(id);
        if (article.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "That article could not be found.");
            return "redirect:/admin/articles/delete";
        }
        model.addAttribute("pageTitle", "Confirm deletion - MP Wiki");
        model.addAttribute("article", article.get());
        return "delete-confirmation";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            articleService.deleteArticle(id);
            redirectAttributes.addFlashAttribute("message", "Article deleted successfully.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/articles/delete";
    }

    // -----------------------------------------------------------------------
    // Categories: create and delete (categories that still contain articles are protected)
    // -----------------------------------------------------------------------

    @GetMapping("/categories/new")
    public String createCategoryForm(Model model) {
        model.addAttribute("pageTitle", "Create category - MP Wiki");
        return "category-form";
    }

    @PostMapping("/categories")
    public String createCategory(@RequestParam("name") String name,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.createCategory(name);
            redirectAttributes.addFlashAttribute("message", "Category created successfully.");
            return "redirect:/admin";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "Create category - MP Wiki");
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("name", name);
            return "category-form";
        }
    }

    @GetMapping("/categories/delete")
    public String deleteCategoriesPage(Model model) {
        model.addAttribute("pageTitle", "Delete categories - MP Wiki");
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("articleCounts", categoryService.getArticleCounts());
        return "delete-categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("message", "Category deleted successfully.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/categories/delete";
    }

    // -----------------------------------------------------------------------
    // Account management: add an admin, list accounts, delete an account
    // -----------------------------------------------------------------------

    @GetMapping("/register")
    public String adminRegisterForm(Model model) {
        model.addAttribute("pageTitle", "MP Wiki - Register Admin");
        return "admin-register";
    }

    @PostMapping("/register")
    public String registerAdmin(@RequestParam("username") String username,
                                @RequestParam("password") String password,
                                @RequestParam("confirmPassword") String confirmPassword,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            authService.registerAdmin(username, password, confirmPassword);
            redirectAttributes.addFlashAttribute("message", "Administrator account created successfully.");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("pageTitle", "MP Wiki - Register Admin");
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("username", username);
            return "admin-register";
        }
    }

    @GetMapping("/users")
    public String manageAccounts(Model model) {
        model.addAttribute("pageTitle", "Manage accounts - MP Wiki");
        model.addAttribute("admins", adminService.getAdministrators());
        model.addAttribute("members", adminService.getRegisteredUsers());
        return "admin-users";
    }

    @GetMapping("/users/{username}/delete")
    public String confirmDeleteAccount(@PathVariable("username") String username, Model model,
                                       RedirectAttributes redirectAttributes) {
        Optional<Admin> admin = adminService.findAdministrator(username);
        if (admin.isPresent()) {
            model.addAttribute("pageTitle", "Confirm deletion - MP Wiki");
            model.addAttribute("accountUsername", admin.get().getUsername());
            model.addAttribute("accountRole", admin.get().getRole());
            model.addAttribute("roleLabel", "administrator");
            return "account-delete-confirmation";
        }
        Optional<User> member = adminService.findMember(username);
        if (member.isPresent()) {
            model.addAttribute("pageTitle", "Confirm deletion - MP Wiki");
            model.addAttribute("accountUsername", member.get().getUsername());
            model.addAttribute("accountRole", "Member");
            model.addAttribute("roleLabel", "user");
            return "account-delete-confirmation";
        }
        redirectAttributes.addFlashAttribute("error", "That account could not be found.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{username}/delete")
    public String deleteAccount(@PathVariable("username") String username,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        String currentUsername = session == null ? "" : (String) session.getAttribute(AuthService.SESSION_USERNAME);
        try {
            if (adminService.findAdministrator(username).isPresent()) {
                adminService.deleteAdministrator(username, currentUsername);
                redirectAttributes.addFlashAttribute("message", "Administrator account \"" + username + "\" deleted.");
            } else {
                adminService.deleteMember(username);
                redirectAttributes.addFlashAttribute("message", "User account \"" + username + "\" deleted.");
            }
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    // -----------------------------------------------------------------------
    // Shared helper for the create/edit article form
    // -----------------------------------------------------------------------

    private void prepareArticleForm(Model model, String mode, Long articleId,
                                    String title, String content, String categoryId) {
        boolean editing = "edit".equals(mode);
        model.addAttribute("pageTitle", (editing ? "Edit article" : "Create article") + " - MP Wiki");
        model.addAttribute("mode", mode);
        model.addAttribute("articleId", articleId);
        model.addAttribute("formTitle", title == null ? "" : title);
        model.addAttribute("formContent", content == null ? "" : content);
        model.addAttribute("formCategoryId", categoryId == null ? "" : categoryId.trim());
        model.addAttribute("categories", categoryService.getAllCategories());
    }
}