package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.repository.ArticleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Business rules for articles: reading, searching and the full CRUD workflow
 * (create, read, update, delete) used by the admin console.
 */
@Service
public class ArticleService {

    private static final int MIN_TITLE_LENGTH = 3;
    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MIN_CONTENT_LENGTH = 10;
    private static final int MAX_CONTENT_LENGTH = 10_000;

    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;

    public ArticleService(ArticleRepository articleRepository, CategoryService categoryService) {
        this.articleRepository = articleRepository;
        this.categoryService = categoryService;
    }

    /** Most recent articles for the home page preview. */
    public List<Article> getRecentArticles(int limit) {
        return articleRepository.findRecent(limit);
    }

    /**
     * Returns articles filtered by an optional keyword and an optional category name.
     * Used by the public article list and the search box.
     */
    public List<Article> getArticles(String keyword, String categoryName) {
        Long categoryId = null;
        if (categoryName != null && !categoryName.isBlank()) {
            Optional<Category> category = categoryService.findByName(categoryName);
            if (category.isEmpty()) {
                // Unknown category name: return an empty result instead of failing.
                return List.of();
            }
            categoryId = category.get().getId();
        }
        return articleRepository.search(keyword, categoryId);
    }

    public Optional<Article> getArticleById(long id) {
        return articleRepository.findById(id);
    }

    public List<Article> getAllArticles() {
        return articleRepository.findAll();
    }

    /**
     * Creates a new article after validating the form fields.
     *
     * @param categoryId     id of an existing category, or "new" when a new category is typed in
     * @param newCategoryName name for the new category (only used when categoryId is "new")
     * @return the generated id of the new article
     */
    public long createArticle(String title, String content, String categoryId, String newCategoryName) {
        String cleanTitle = validateTitle(title);
        String cleanContent = validateContent(content);
        Category category = resolveCategory(categoryId, newCategoryName);
        Article article = new Article(null, cleanTitle, cleanContent, category, LocalDateTime.now());
        return articleRepository.save(article);
    }

    /** Updates an existing article (title, content and category can all change). */
    public void updateArticle(long id, String title, String content, String categoryId, String newCategoryName) {
        Article existing = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found."));
        existing.setTitle(validateTitle(title));
        existing.setContent(validateContent(content));
        existing.setCategory(resolveCategory(categoryId, newCategoryName));
        articleRepository.update(existing);
    }

    /** Deletes an article by id. */
    public void deleteArticle(long id) {
        if (articleRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Article not found.");
        }
        articleRepository.deleteById(id);
    }

    /**
     * Turns the submitted category choice into a Category object.
     * Either an existing category is selected, or a new one is created on the fly.
     */
    private Category resolveCategory(String categoryId, String newCategoryName) {
        boolean createNew = categoryId == null || categoryId.isBlank() || "new".equalsIgnoreCase(categoryId.trim());
        if (createNew) {
            return categoryService.createCategory(newCategoryName);
        }
        long parsedId;
        try {
            parsedId = Long.parseLong(categoryId.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Please choose a valid category.");
        }
        return categoryService.getCategoryById(parsedId)
                .orElseThrow(() -> new IllegalArgumentException("The selected category no longer exists."));
    }

    private String validateTitle(String title) {
        String clean = title == null ? "" : title.strip();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (clean.length() < MIN_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be at least " + MIN_TITLE_LENGTH + " characters long.");
        }
        if (clean.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title must be no longer than " + MAX_TITLE_LENGTH + " characters.");
        }
        return clean;
    }

    private String validateContent(String content) {
        String clean = content == null ? "" : content.strip();
        if (clean.isEmpty()) {
            throw new IllegalArgumentException("Article content is required.");
        }
        if (clean.length() < MIN_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Article content must be at least " + MIN_CONTENT_LENGTH + " characters long.");
        }
        if (clean.length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("Article content must be no longer than " + MAX_CONTENT_LENGTH + " characters.");
        }
        return clean;
    }
}