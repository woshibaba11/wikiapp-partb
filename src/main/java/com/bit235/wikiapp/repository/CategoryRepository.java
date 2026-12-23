package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

/**
 * Data-access layer for wiki categories (table: categories).
 */
@Repository
public class CategoryRepository {

    private static final RowMapper<Category> CATEGORY_ROW_MAPPER = (resultSet, rowNumber) -> new Category(
            resultSet.getLong("id"),
            resultSet.getString("name")
    );

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Returns every category sorted alphabetically. */
    public List<Category> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name FROM categories ORDER BY LOWER(name)",
                CATEGORY_ROW_MAPPER);
    }

    /** Finds one category by its primary key. */
    public Optional<Category> findById(long id) {
        List<Category> matches = jdbcTemplate.query(
                "SELECT id, name FROM categories WHERE id = ?",
                CATEGORY_ROW_MAPPER, id);
        return matches.stream().findFirst();
    }

    /** Finds one category by name (case-insensitive). */
    public Optional<Category> findByName(String name) {
        List<Category> matches = jdbcTemplate.query(
                "SELECT id, name FROM categories WHERE LOWER(name) = LOWER(?)",
                CATEGORY_ROW_MAPPER, name);
        return matches.stream().findFirst();
    }

    /** True if a category with this name already exists. */
    public boolean existsByName(String name) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)",
                Integer.class, name);
        return total != null && total > 0;
    }

    /** Total number of categories. */
    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categories", Long.class);
        return total == null ? 0L : total;
    }

    /** Inserts a new category and returns the generated primary key. */
    public long save(Category category) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO categories (name) VALUES (?)",
                    new String[]{"id"});
            statement.setString(1, category.getName());
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? -1L : key.longValue();
    }

    /** Deletes the category with the given id. */
    public int deleteById(long id) {
        return jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }
}