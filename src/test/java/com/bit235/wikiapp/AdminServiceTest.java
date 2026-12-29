package com.bit235.wikiapp;

import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.service.AdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the login rule and proves that the password column holds a hash.
 * The seeded accounts come from DataSeeder: mingyu/123 and the test record 1/1.
 */
@SpringBootTest
class AdminServiceTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminRepository adminRepository;

    @Test
    void storedPasswordIsAHashNotPlainText() {
        String stored = adminRepository.findByUsernameIgnoreCase("1").orElseThrow().getPasswordHash();

        assertNotEquals("1", stored, "the password must not be stored as plain text");
        assertTrue(stored.startsWith("$2"), "BCrypt hashes start with $2");
        assertTrue(stored.length() >= 60);
    }

    @Test
    void correctCredentialsAreAccepted() {
        assertTrue(adminService.login("mingyu", "123"));
        assertTrue(adminService.login("1", "1"));
    }

    @Test
    void usernameIgnoresCaseAndSpaces() {
        assertTrue(adminService.login("  MINGYU ", "123"));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertFalse(adminService.login("mingyu", "1234"));
    }

    @Test
    void unknownUserAndEmptyInputAreRejected() {
        assertFalse(adminService.login("nobody", "123"));
        assertFalse(adminService.login("", ""));
        assertFalse(adminService.login(null, null));
    }
}
