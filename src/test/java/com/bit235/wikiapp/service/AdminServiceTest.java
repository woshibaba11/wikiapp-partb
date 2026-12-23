package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for account administration rules.
 */
@SpringBootTest
@Transactional
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Test
    @DisplayName("The administrators list contains the required test account 1")
    void administratorsListContainsTestAccount() {
        List<Admin> admins = adminService.getAdministrators();

        assertTrue(admins.stream().anyMatch(admin -> admin.getUsername().equals("1")));
        assertTrue(admins.stream().anyMatch(admin -> admin.getUsername().equals("Admin")));
    }

    @Test
    @DisplayName("An administrator cannot delete the account they are signed in with")
    void cannotDeleteCurrentlySignedInAccount() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> adminService.deleteAdministrator("Admin", "Admin"));

        assertTrue(exception.getMessage().contains("currently signed in"));
        assertTrue(adminService.findAdministrator("Admin").isPresent());
    }

    @Test
    @DisplayName("Another administrator account can be deleted")
    void canDeleteAnotherAdministrator() {
        adminService.deleteAdministrator("Eric", "Admin");

        assertTrue(adminService.findAdministrator("Eric").isEmpty());
    }

    @Test
    @DisplayName("A registered member account can be deleted")
    void canDeleteRegisteredMember() {
        adminService.deleteMember("Paul");

        assertFalse(adminService.findMember("Paul").isPresent());
    }

    @Test
    @DisplayName("Deleting an unknown account raises a clear error")
    void deletingUnknownAccountFails() {
        assertThrows(IllegalArgumentException.class, () -> adminService.deleteAdministrator("ghost", "Admin"));
        assertThrows(IllegalArgumentException.class, () -> adminService.deleteMember("ghost"));
    }
}