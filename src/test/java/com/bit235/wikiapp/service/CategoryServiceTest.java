package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for category creation, validation and safe deletion.
 */
@SpringBootTest
@Transactional
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Test
    @DisplayName("Create: a valid category name is trimmed and saved")
    void createCategorySavesTrimmedName() {
        Category created = categoryService.createCategory("  Business  ");

        assertNotNull(created.getId());
        assertEquals("Business", created.getName());
        assertTrue(categoryService.findByName("business").isPresent());
    }

    @Test
    @DisplayName("Validation: duplicate names (any case) and too-short names are rejected")
    void createCategoryRejectsInvalidNames() {
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("community"));
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("A"));
        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory("  "));
    }

    @Test
    @DisplayName("Delete: a category that still contains articles cannot be deleted")
    void deletingCategoryWithArticlesIsBlocked() {
        Category technology = categoryService.findByName("Technology").orElseThrow();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> categoryService.deleteCategory(technology.getId()));

        assertTrue(exception.getMessage().contains("article"));
        assertTrue(categoryService.getCategoryById(technology.getId()).isPresent());
    }

    @Test
    @DisplayName("Delete: an empty category can be deleted")
    void deletingEmptyCategorySucceeds() {
        Category created = categoryService.createCategory("Business");

        categoryService.deleteCategory(created.getId());

        assertTrue(categoryService.getCategoryById(created.getId()).isEmpty());
    }

    @Test
    @DisplayName("Article counts per category are reported for the delete page")
    void articleCountsMatchSeedData() {
        Long technologyId = categoryService.findByName("Technology").orElseThrow().getId();

        assertEquals(1L, categoryService.getArticleCounts().get(technologyId));
    }
}