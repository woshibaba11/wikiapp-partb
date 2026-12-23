package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.User;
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
 * Data-access layer for registered community members (table: users).
 */
@Repository
public class UserRepository {

    private static final RowMapper<User> USER_ROW_MAPPER = (resultSet, rowNumber) -> new User(
            resultSet.getLong("id"),
            resultSet.getString("username"),
            resultSet.getString("password_hash"),
            resultSet.getTimestamp("created_at").toLocalDateTime()
    );

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Returns every registered member, sorted by username. */
    public List<User> findAll() {
        return jdbcTemplate.query(
                "SELECT id, username, password_hash, created_at FROM users ORDER BY LOWER(username)",
                USER_ROW_MAPPER);
    }

    /** Finds one member by username (case-insensitive). */
    public Optional<User> findByUsername(String username) {
        List<User> matches = jdbcTemplate.query(
                "SELECT id, username, password_hash, created_at FROM users WHERE LOWER(username) = LOWER(?)",
                USER_ROW_MAPPER, username);
        return matches.stream().findFirst();
    }

    /** True if the username is already used by a member. */
    public boolean existsByUsername(String username) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)",
                Integer.class, username);
        return total != null && total > 0;
    }

    /** Inserts a new member and returns the generated primary key. */
    public long save(User user) {
        LocalDateTime createdAt = user.getCreatedAt() == null ? LocalDateTime.now() : user.getCreatedAt();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (username, password_hash, created_at) VALUES (?, ?, ?)",
                    new String[]{"id"});
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setTimestamp(3, Timestamp.valueOf(createdAt));
            return statement;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return key == null ? -1L : key.longValue();
    }

    /** Deletes the member with the given username. */
    public int deleteByUsername(String username) {
        return jdbcTemplate.update("DELETE FROM users WHERE LOWER(username) = LOWER(?)", username);
    }
}