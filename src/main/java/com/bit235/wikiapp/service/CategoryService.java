package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Category;
import com.bit235.wikiapp.repository.ArticleRepository;
import com.bit235.wikiapp.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Business rules for categories: listing, creation and safe deletion.
 */
@Service
public class CategoryService {

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 40;

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository, ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<Category> getCategoryById(long id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return categoryRepository.findByName(name.trim());
    }

    /**
     * Validates and stores a new category.
     *
     * @throws IllegalArgumentException when the name is empty, too long or already exists
     */
    public Category createCategory(String name) {
        String cleanName = name == null ? "" : name.strip();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        if (cleanName.length() < MIN_NAME_LENGTH) {
            throw new IllegalArgumentException("Category name must be at least " + MIN_NAME_LENGTH + " characters long.");
        }
        if (cleanName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Category name must be no longer than " + MAX_NAME_LENGTH + " characters.");
        }
        if (categoryRepository.existsByName(cleanName)) {
            throw new IllegalArgumentException("A category named \"" + cleanName + "\" already exists.");
        }
        Category category = new Category(null, cleanName);
        long generatedId = categoryRepository.save(category);
        category.setId(generatedId);
        return category;
    }

    /**
     * Deletes a category only when no article is using it, so articles can never
     * be left without a category.
     */
    public void deleteCategory(long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found."));
        long articleCount = articleRepository.countByCategoryId(id);
        if (articleCount > 0) {
            throw new IllegalArgumentException("Cannot delete \"" + category.getName() + "\" because "
                    + articleCount + " article(s) still belong to it.");
        }
        categoryRepository.deleteById(id);
    }

    /** How many articles each category holds - shown on the delete-categories page. */
    public Map<Long, Long> getArticleCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Category category : categoryRepository.findAll()) {
            counts.put(category.getId(), articleRepository.countByCategoryId(category.getId()));
        }
        return counts;
    }
}