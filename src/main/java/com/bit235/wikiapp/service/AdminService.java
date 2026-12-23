package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.model.User;
import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Account administration: listing administrators / members and removing them.
 * Rules such as "you cannot delete yourself" live here so every caller obeys them.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;

    public AdminService(AdminRepository adminRepository, UserRepository userRepository) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
    }

    public List<Admin> getAdministrators() {
        return adminRepository.findAll();
    }

    public List<User> getRegisteredUsers() {
        return userRepository.findAll();
    }

    public Optional<Admin> findAdministrator(String username) {
        return adminRepository.findByUsername(username);
    }

    public Optional<User> findMember(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Deletes an administrator account.
     * The signed-in account and the last remaining administrator are protected.
     */
    public void deleteAdministrator(String username, String currentUsername) {
        Admin admin = adminRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Administrator not found: " + username));
        if (admin.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new IllegalArgumentException("You cannot delete the account you are currently signed in with.");
        }
        if (adminRepository.count() <= 1) {
            throw new IllegalArgumentException("The last administrator account cannot be deleted.");
        }
        adminRepository.deleteByUsername(admin.getUsername());
    }

    /** Deletes a registered community member. */
    public void deleteMember(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        userRepository.deleteByUsername(user.getUsername());
    }
}