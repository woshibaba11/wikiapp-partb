package com.bit235.wikiapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * A wiki article. Each article stores its title, full content, the category it
 * belongs to and the moment it was created.
 */
public class Article {

    /** Number of characters shown on preview cards (requirement: about 120-150). */
    public static final int EXCERPT_LENGTH = 140;

    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    private Long id;
    private String title;
    private String content;
    private Category category;
    private LocalDateTime createdAt;

    public Article() {
    }

    public Article(Long id, String title, String content, Category category, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Short preview used on the home page, article list and delete pages.
     * Whitespace is collapsed so line breaks in the stored content do not break cards.
     */
    public String getExcerpt() {
        if (content == null) {
            return "";
        }
        String clean = content.strip().replaceAll("\\s+", " ");
        if (clean.length() <= EXCERPT_LENGTH) {
            return clean;
        }
        return clean.substring(0, EXCERPT_LENGTH).strip() + "...";
    }

    /** Creation date formatted like "20 March 2023" for the article detail page. */
    public String getCreatedOn() {
        return createdAt == null ? "" : createdAt.format(DISPLAY_DATE);
    }
}