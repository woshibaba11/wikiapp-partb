package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the article CRUD workflow and search.
 */
@SpringBootTest
@Transactional
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CategoryService categoryService;

    private Category category(String name) {
        return categoryService.findByName(name).orElseThrow();
    }

    @Test
    @DisplayName("Seed data: three starter articles, newest first")
    void seededArticlesAreListedNewestFirst() {
        List<Article> articles = articleService.getAllArticles();

        assertTrue(articles.size() >= 3);
        assertEquals("Welcome to the community", articles.get(0).getTitle());
        assertEquals("Community", articles.get(0).getCategory().getName());
    }

    @Test
    @DisplayName("Create: a valid article is saved with its existing category")
    void createArticleWithExistingCategory() {
        Long technologyId = category("Technology").getId();

        long id = articleService.createArticle(
                "Machine Learning",
                "Machine Learning (ML) is a subset of artificial intelligence that learns patterns from data.",
                String.valueOf(technologyId), null);

        Article saved = articleService.getArticleById(id).orElseThrow();
        assertEquals("Machine Learning", saved.getTitle());
        assertEquals("Technology", saved.getCategory().getName());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    @DisplayName("Create: choosing a new category creates the category and links the article")
    void createArticleWithNewCategory() {
        long id = articleService.createArticle(
                "Small business marketing",
                "A practical introduction to marketing a small business online.",
                "new", "Business");

        Article saved = articleService.getArticleById(id).orElseThrow();
        assertEquals("Business", saved.getCategory().getName());
        assertTrue(categoryService.findByName("Business").isPresent());
    }

    @Test
    @DisplayName("Validation: blank title, short content or missing category are rejected")
    void createArticleRejectsInvalidInput() {
        Long technologyId = category("Technology").getId();

        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle(" ", "This content is long enough.", String.valueOf(technologyId), null));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid title", "short", String.valueOf(technologyId), null));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid title", "This content is long enough.", "", null));
        assertThrows(IllegalArgumentException.class,
                () -> articleService.createArticle("Valid title", "This content is long enough.", "new", ""));
    }

    @Test
    @DisplayName("Search: keyword and category filters return matching articles")
    void searchFiltersByKeywordAndCategory() {
        List<Article> javaResults = articleService.getArticles("java", null);
        assertTrue(javaResults.stream().anyMatch(a -> a.getTitle().equals("Getting started with Java")));

        List<Article> technologyArticles = articleService.getArticles(null, "Technology");
        assertEquals(1, technologyArticles.size());
        assertEquals("A brief history of the web", technologyArticles.get(0).getTitle());

        List<Article> combined = articleService.getArticles("virtual machine", "Programming");
        assertEquals(1, combined.size());
        assertEquals("Getting started with Java", combined.get(0).getTitle());

        assertTrue(articleService.getArticles("no-such-keyword-xyz", null).isEmpty());
        assertTrue(articleService.getArticles(null, "Unknown Category").isEmpty());
    }

    @Test
    @DisplayName("Excerpt: preview is limited to about 140 characters and ends with ...")
    void excerptIsShortenedForPreviewCards() {
        String longContent = "A".repeat(300);
        long id = articleService.createArticle("Long article", longContent, String.valueOf(category("Technology").getId()), null);

        String excerpt = articleService.getArticleById(id).orElseThrow().getExcerpt();
        assertEquals(Article.EXCERPT_LENGTH + 3, excerpt.length());
        assertTrue(excerpt.endsWith("..."));
    }

    @Test
    @DisplayName("Update: title, content and category can be changed")
    void updateArticleChangesFields() {
        long id = articleService.createArticle("Old title", "Old content that is long enough.", String.valueOf(category("Technology").getId()), null);

        articleService.updateArticle(id, "New title", "New content that is also long enough.", String.valueOf(category("Community").getId()), null);

        Article updated = articleService.getArticleById(id).orElseThrow();
        assertEquals("New title", updated.getTitle());
        assertEquals("New content that is also long enough.", updated.getContent());
        assertEquals("Community", updated.getCategory().getName());
    }

    @Test
    @DisplayName("Delete: an article is removed from the repository")
    void deleteArticleRemovesIt() {
        long id = articleService.createArticle("Delete me", "This article will be deleted during the test.", String.valueOf(category("Technology").getId()), null);

        articleService.deleteArticle(id);

        assertFalse(articleService.getArticleById(id).isPresent());
        assertThrows(IllegalArgumentException.class, () -> articleService.deleteArticle(id));
    }
}