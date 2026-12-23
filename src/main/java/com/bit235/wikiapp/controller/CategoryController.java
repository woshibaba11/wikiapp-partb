package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.service.ArticleService;
import com.bit235.wikiapp.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Public category pages: the grid of all categories and the list of articles
 * inside one category (e.g. /categories/Community).
 */
@Controller
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    @GetMapping("/categories")
    public String categories(@RequestParam(value = "notFound", required = false) String notFound, Model model) {
        model.addAttribute("pageTitle", "Categories - MP Wiki");
        model.addAttribute("categories", categoryService.getAllCategories());
        if (notFound != null) {
            model.addAttribute("error", "That category could not be found.");
        }
        return "categories";
    }

    /** Shows all articles that belong to one category, reusing the articles template. */
    @GetMapping("/categories/{name}")
    public String articlesInCategory(@PathVariable("name") String name,
                                     @RequestParam(value = "q", required = false) String query,
                                     Model model) {
        Optional<Category> category = categoryService.findByName(name);
        if (category.isEmpty()) {
            return "redirect:/categories?notFound=1";
        }
        model.addAttribute("pageTitle", "Articles - MP Wiki");
        model.addAttribute("articles", articleService.getArticles(query, category.get().getName()));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("activeCategory", category.get().getName());
        return "articles";
    }
}