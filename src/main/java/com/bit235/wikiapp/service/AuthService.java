package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.model.User;
import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Handles authentication (login) and account registration.
 * Passwords are always hashed with {@link PasswordHasher} before they are stored,
 * and a submitted password is only ever compared against the stored hash.
 */
@Service
public class AuthService {

    /** Role names kept in the HTTP session. */
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_MEMBER = "MEMBER";

    /** HTTP session attribute names shared by controllers and the admin interceptor. */
    public static final String SESSION_USERNAME = "currentUsername";
    public static final String SESSION_ROLE = "currentRole";
    public static final String SESSION_NOTICE = "loginNotice";

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 64;

    /** Small result object returned after a successful login. */
    public record AuthenticatedAccount(String username, String role) {
        public boolean isAdmin() {
            return ROLE_ADMIN.equals(role);
        }
    }

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthService(AdminRepository adminRepository,
                       UserRepository userRepository,
                       PasswordHasher passwordHasher) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    /**
     * Checks the username and password.
     * Administrators are checked first, then registered members.
     *
     * @return the authenticated account, or an empty Optional when the credentials are wrong
     */
    public Optional<AuthenticatedAccount> authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        String cleanUsername = username.trim();

        Optional<Admin> admin = adminRepository.findByUsername(cleanUsername);
        if (admin.isPresent()) {
            // Compare the submitted password with the stored hash - never with plain text.
            if (passwordHasher.matches(rawPassword, admin.get().getPasswordHash())) {
                return Optional.of(new AuthenticatedAccount(admin.get().getUsername(), ROLE_ADMIN));
            }
            return Optional.empty();
        }

        Optional<User> user = userRepository.findByUsername(cleanUsername);
        if (user.isPresent()) {
            if (passwordHasher.matches(rawPassword, user.get().getPasswordHash())) {
                return Optional.of(new AuthenticatedAccount(user.get().getUsername(), ROLE_MEMBER));
            }
        }
        return Optional.empty();
    }

    /** Creates a new administrator account (used by the "Add Admin" page). */
    public Admin registerAdmin(String username, String password, String confirmPassword) {
        String cleanUsername = validateNewAccount(username, password, confirmPassword);
        Admin admin = new Admin(null, cleanUsername, passwordHasher.hash(password), "Admin", LocalDateTime.now());
        admin.setId(adminRepository.save(admin));
        return admin;
    }

    /** Creates a new community member account (used by the public registration page). */
    public User registerMember(String username, String password, String confirmPassword) {
        String cleanUsername = validateNewAccount(username, password, confirmPassword);
        User user = new User(null, cleanUsername, passwordHasher.hash(password), LocalDateTime.now());
        user.setId(userRepository.save(user));
        return user;
    }

    /**
     * Shared server-side validation for both registration forms.
     * (The browser also validates with HTML attributes and app.js, but the server
     * must never rely on client-side checks alone.)
     */
    private String validateNewAccount(String username, String password, String confirmPassword) {
        String cleanUsername = username == null ? "" : username.trim();
        if (!USERNAME_PATTERN.matcher(cleanUsername).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-20 characters and may only contain letters, numbers and underscores.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be no longer than " + MAX_PASSWORD_LENGTH + " characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match. Please re-enter them.");
        }
        if (adminRepository.existsByUsername(cleanUsername) || userRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("The username \"" + cleanUsername + "\" is already taken.");
        }
        return cleanUsername;
    }
}