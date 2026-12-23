package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Public article pages: the searchable article list and the single-article view.
 * Guests and members can both read these pages; editing lives in AdminController.
 */
@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** Article list with optional keyword search and category filter. */
    @GetMapping("/articles")
    public String articles(@RequestParam(value = "q", required = false) String query,
                           @RequestParam(value = "category", required = false) String category,
                           @RequestParam(value = "notFound", required = false) String notFound,
                           Model model) {
        model.addAttribute("pageTitle", "Articles - MP Wiki");
        model.addAttribute("articles", articleService.getArticles(query, category));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("activeCategory", category != null && !category.isBlank() ? category : null);
        if (notFound != null) {
            model.addAttribute("error", "That article could not be found or has been deleted.");
        }
        return "articles";
    }

    /** Single article page: title, creation date, category link and full content. */
    @GetMapping("/articles/{id}")
    public String articleDetail(@PathVariable("id") long id, Model model) {
        Optional<Article> article = articleService.getArticleById(id);
        if (article.isEmpty()) {
            return "redirect:/articles?notFound=1";
        }
        model.addAttribute("pageTitle", article.get().getTitle() + " - MP Wiki");
        model.addAttribute("article", article.get());
        return "article";
    }
}