package com.bit235.wikiapp;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.repository.AdminRepository;
import com.bit235.wikiapp.service.AdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Sign-up rules: what gets stored, what gets refused, and that an account made
 * through the registration form can then be used on the login page.
 */
@SpringBootTest
class RegistrationTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registeredAccountIsStoredAsAHashAndCanLogIn() {
        Admin created = adminService.register("mira_09", "wiki2026", "wiki2026");

        String stored = adminRepository.findByUsernameIgnoreCase("mira_09").orElseThrow().getPasswordHash();
        assertNotEquals("wiki2026", stored, "the typed password must not be saved");
        assertEquals(created.getPasswordHash(), stored);
        assertTrue(passwordEncoder.matches("wiki2026", stored));

        assertTrue(adminService.login("mira_09", "wiki2026"));
        assertFalse(adminService.login("mira_09", "wiki2025"));
    }

    @Test
    void sameUsernameCannotBeRegisteredTwiceEvenInAnotherCase() {
        adminService.register("tester01", "secret1", "secret1");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> adminService.register("Tester01", "another", "another"));

        assertTrue(error.getMessage().contains("already taken"), error.getMessage());
    }

    @Test
    void shortPasswordAndMismatchAreRefused() {
        IllegalArgumentException tooShort = assertThrows(IllegalArgumentException.class,
                () -> adminService.register("shorty", "abc", "abc"));
        assertTrue(tooShort.getMessage().contains("at least 6"));

        IllegalArgumentException mismatch = assertThrows(IllegalArgumentException.class,
                () -> adminService.register("mismatch01", "secret1", "secret2"));
        assertTrue(mismatch.getMessage().contains("do not match"));

        assertFalse(adminRepository.findByUsernameIgnoreCase("shorty").isPresent());
    }

    @Test
    void usernameWithSpacesOrOddCharactersIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> adminService.register("two words", "secret1", "secret1"));
        assertThrows(IllegalArgumentException.class, () -> adminService.register("ab", "secret1", "secret1"));
        assertThrows(IllegalArgumentException.class, () -> adminService.register("", "secret1", "secret1"));
    }

    @Test
    void seededAccountCannotBeTakenOverByTheForm() {
        assertTrue(adminService.usernameTaken("MINGYU"));
        assertThrows(IllegalArgumentException.class, () -> adminService.register("mingyu", "newpass1", "newpass1"));
        assertTrue(adminService.login("mingyu", "123"), "the original password still works");
    }
}
