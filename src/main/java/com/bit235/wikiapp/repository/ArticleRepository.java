package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.Article;
import com.bit235.wikiapp.model.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data-access layer for wiki articles (table: articles joined with categories).
 * Articles are always read together with their category so the view can show
 * the category name without a second query.
 */
@Repository
public class ArticleRepository {

    /** SELECT part shared by every article query. */
    private static final String BASE_SELECT =
            "SELECT a.id, a.title, a.content, a.created_at, a.category_id, c.name AS category_name "
                    + "FROM articles a JOIN categories c ON c.id = a.category_id ";

    /** Newest articles first; the id breaks ties when two rows share a timestamp. */
    private static final String NEWEST_FIRST = " ORDER BY a.created_at DESC, a.id DESC";

    private static final RowMapper<Article> ARTICLE_ROW_MAPPER = (resultSet, rowNumber) -> {
        Category category = new Category(
                resultSet.getLong("category_id"),
                resultSet.getString("category_name"));
        return new Article(
                resultSet.getLong("id"),
                resultSet.getString("title"),
                resultSet.getString("content"),
                category,
                resultSet.getTimestamp("created_at").toLocalDateTime());
    };

    private final JdbcTemplate jdbcTemplate;

    public ArticleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** All articles, newest first. */
    public List<Article> findAll() {
        return jdbcTemplate.query(BASE_SELECT + NEWEST_FIRST, ARTICLE_ROW_MAPPER);
    }

    /** The most recent articles (used by the home page preview). */
    public List<Article> findRecent(int limit) {
        return jdbcTemplate.query(BASE_SELECT + NEWEST_FIRST + " LIMIT ?", ARTICLE_ROW_MAPPER, limit);
    }

    /** Finds one article by its primary key. */
    public Optional<Article> findById(long id) {
        List<Article> matches = jdbcTemplate.query(BASE_SELECT + " WHERE a.id = ?", ARTICLE_ROW_MAPPER, id);
        return matches.stream().findFirst();
    }

    /**
     * Searches articles by keyword and/or category.
     * The SQL is assembled with fixed fragments only; every user value is
     * passed as a "?" parameter, so the query stays safe from SQL injection.
     *
     * @param keyword    text matched against title, content and category name (may be null/blank)
     * @param categoryId only articles in this category are returned (may be null for all)
     */
    public List<Article> search(String keyword, Long categoryId) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        List<String> conditions = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            conditions.add("(LOWER(a.title) LIKE ? OR LOWER(a.content) LIKE ? OR LOWER(c.name) LIKE ?)");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        if (categoryId != null) {
            conditions.add("a.category_id = ?");
            parameters.add(categoryId);
        }
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        sql.append(NEWEST_FIRST);

        return jdbcTemplate.query(sql.toString(), ARTICLE_ROW_MAPPER, parameters.toArray());
    }

    /** Number of articles that belong to a category (used before deleting a category). */
    public long countByCategoryId(long categoryId) {
        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM articles WHERE category_id = ?", Long.class, categoryId);
        return total == null ? 0L : total;
    }

    /** Inserts a new article and returns the generated primary key. */
    public long save(Article article) {
        LocalDateTime createdAt = article.getCreatedAt() == null ? LocalDateTime.now() : article.getCreatedAt();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO articles (title, content, category_id, created_at) VALUES (?, ?, ?, ?)",
                    new String[]{"id"});
            statement.setString(1, article.getTitle());
            statement.setString(2, article.getContent());
            statement.setLong(3, article.getCategory().getId());
            statement.setTimestamp(4, Timestamp.valueOf(createdAt));
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? -1L : key.longValue();
    }

    /** Updates the title, content and category of an existing article. */
    public int update(Article article) {
        return jdbcTemplate.update(
                "UPDATE articles SET title = ?, content = ?, category_id = ? WHERE id = ?",
                article.getTitle(), article.getContent(), article.getCategory().getId(), article.getId());
    }

    /** Deletes one article. */
    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM articles WHERE id = ?", id);
    }
}