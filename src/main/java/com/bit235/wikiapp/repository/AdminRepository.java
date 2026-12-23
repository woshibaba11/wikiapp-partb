package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.Admin;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data-access layer for administrator accounts (table: admins).
 * All SQL uses "?" placeholders so user input can never be executed as SQL
 * (this is what protects the application from SQL injection).
 */
@Repository
public class AdminRepository {

    /** Maps one database row of the admins table to an Admin object. */
    private static final RowMapper<Admin> ADMIN_ROW_MAPPER = (resultSet, rowNumber) -> new Admin(
            resultSet.getLong("id"),
            resultSet.getString("username"),
            resultSet.getString("password_hash"),
            resultSet.getString("role"),
            resultSet.getTimestamp("created_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;

    public AdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Returns every administrator, sorted by username. */
    public List<Admin> findAll() {
        return jdbcTemplate.query(
                "SELECT id, username, password_hash, role, created_at FROM admins ORDER BY LOWER(username)",
                ADMIN_ROW_MAPPER);
    }

    /** Finds one administrator by username (case-insensitive). */
    public Optional<Admin> findByUsername(String username) {
        List<Admin> matches = jdbcTemplate.query(
                "SELECT id, username, password_hash, role, created_at FROM admins WHERE LOWER(username) = LOWER(?)",
                ADMIN_ROW_MAPPER, username);
        return matches.stream().findFirst();
    }

    /** True if the username is already used by an administrator. */
    public boolean existsByUsername(String username) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admins WHERE LOWER(username) = LOWER(?)",
                Integer.class, username);
        return total != null && total > 0;
    }

    /** Number of administrator accounts (used to protect the last remaining admin). */
    public long count() {
        Long total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM admins", Long.class);
        return total == null ? 0L : total;
    }

    /** Inserts a new administrator and returns the generated primary key. */
    public long save(Admin admin) {
        LocalDateTime createdAt = admin.getCreatedAt() == null ? LocalDateTime.now() : admin.getCreatedAt();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO admins (username, password_hash, role, created_at) VALUES (?, ?, ?, ?)",
                    new String[]{"id"});
            statement.setString(1, admin.getUsername());
            statement.setString(2, admin.getPasswordHash());
            statement.setString(3, admin.getRole() == null ? "Admin" : admin.getRole());
            statement.setTimestamp(4, Timestamp.valueOf(createdAt));
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? -1L : key.longValue();
    }

    /** Deletes the administrator with the given username. */
    public int deleteByUsername(String username) {
        return jdbcTemplate.update("DELETE FROM admins WHERE LOWER(username) = LOWER(?)", username);
    }
}