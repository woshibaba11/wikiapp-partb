package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.repository.UserRepository;
import com.bit235.wikiapp.service.AuthService.AuthenticatedAccount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for login validation and account registration.
 * Uses the in-memory test database (src/test/resources/application.properties)
 * and rolls back every change after each test.
 */
@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("The required test record 1 / 1 logs in as an administrator")
    void testRecordOneOneLogsInAsAdmin() {
        Optional<AuthenticatedAccount> result = authService.authenticate("1", "1");

        assertTrue(result.isPresent(), "test account 1/1 must be able to sign in");
        assertEquals("1", result.get().username());
        assertEquals(AuthService.ROLE_ADMIN, result.get().role());
        assertTrue(result.get().isAdmin());
    }

    @Test
    @DisplayName("Seeded administrator Admin / admin123 logs in")
    void seededAdminLogsIn() {
        Optional<AuthenticatedAccount> result = authService.authenticate("Admin", "admin123");

        assertTrue(result.isPresent());
        assertEquals(AuthService.ROLE_ADMIN, result.get().role());
    }

    @Test
    @DisplayName("Wrong password or unknown username is rejected")
    void wrongCredentialsAreRejected() {
        assertTrue(authService.authenticate("Admin", "wrong-password").isEmpty());
        assertTrue(authService.authenticate("nobody", "admin123").isEmpty());
        assertTrue(authService.authenticate("", "").isEmpty());
    }

    @Test
    @DisplayName("A registered member signs in with the MEMBER role")
    void registeredMemberLogsInWithMemberRole() {
        Optional<AuthenticatedAccount> result = authService.authenticate("Paul", "paul1234");

        assertTrue(result.isPresent());
        assertEquals(AuthService.ROLE_MEMBER, result.get().role());
        assertFalse(result.get().isAdmin());
    }

    @Test
    @DisplayName("Passwords are stored as hashes, never as plain text")
    void passwordsAreStoredAsHashes() {
        Admin testAdmin = adminRepository.findByUsername("1").orElseThrow();
        assertNotEquals("1", testAdmin.getPasswordHash());
        assertTrue(testAdmin.getPasswordHash().startsWith("pbkdf2$"));

        assertNotEquals("paul1234", userRepository.findByUsername("Paul").orElseThrow().getPasswordHash());
    }

    @Test
    @DisplayName("Registering a member stores a hash and the new account can log in")
    void registerMemberCreatesUsableAccount() {
        authService.registerMember("new_member", "secret123", "secret123");

        String storedHash = userRepository.findByUsername("new_member").orElseThrow().getPasswordHash();
        assertNotEquals("secret123", storedHash);
        assertTrue(authService.authenticate("new_member", "secret123").isPresent());
    }

    @Test
    @DisplayName("Registering an admin stores a hash and the new admin can log in")
    void registerAdminCreatesUsableAccount() {
        authService.registerAdmin("new_admin", "secret123", "secret123");

        Optional<AuthenticatedAccount> result = authService.authenticate("new_admin", "secret123");
        assertTrue(result.isPresent());
        assertEquals(AuthService.ROLE_ADMIN, result.get().role());
    }

    @Test
    @DisplayName("Registration rejects mismatched passwords")
    void registrationRejectsMismatchedPasswords() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> authService.registerMember("someone", "secret123", "different123"));
        assertTrue(exception.getMessage().contains("do not match"));
    }

    @Test
    @DisplayName("Registration rejects short passwords and duplicate usernames")
    void registrationRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.registerMember("someone", "123", "123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.registerMember("Paul", "secret123", "secret123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.registerAdmin("Admin", "secret123", "secret123"));
    }
}