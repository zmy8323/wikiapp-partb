package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Login checks for the admin area.
 *
 * The password typed into the form is hashed with BCrypt and compared with the
 * hash stored in the database. The plain password is never saved, so reading the
 * admins table does not reveal any usable password, and two records with the
 * same password still have different hashes because BCrypt salts each one.
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** 3 to 30 characters, letters, digits, dot, dash or underscore. */
    private static final Pattern USERNAME_RULE = Pattern.compile("[A-Za-z0-9._-]{3,30}");

    private static final int MIN_PASSWORD_LENGTH = 6;

    /**
     * @return true when the username exists and the password matches its hash
     */
    public boolean login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }
        return adminRepository.findByUsernameIgnoreCase(username.trim())
                .map(admin -> passwordEncoder.matches(password, admin.getPasswordHash()))
                .orElse(false);
    }

    /** Hashes a password for a new admin record; used by the data seeder. */
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /** Creates an admin record from a plain password. */
    public Admin create(String username, String rawPassword) {
        return adminRepository.save(new Admin(username.trim(), hash(rawPassword)));
    }

    /** True when that name is already in the admins table, ignoring case. */
    public boolean usernameTaken(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return adminRepository.findByUsernameIgnoreCase(username.trim()).isPresent();
    }

    /**
     * Creates an account from the sign-up form.
     *
     * The same checks run here and in the browser, but this is the copy that
     * counts: a request that skips the JavaScript is stopped by these rules and
     * the message is shown on the form. The password is hashed before it reaches
     * the database, exactly like the seeded accounts.
     *
     * @throws IllegalArgumentException with a message meant for the form
     */
    public Admin register(String username, String password, String confirmPassword) {
        String name = username == null ? "" : username.trim();

        if (!USERNAME_RULE.matcher(name).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3 to 30 characters: letters, digits, dot, dash or underscore.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        if (confirmPassword == null || !password.equals(confirmPassword)) {
            throw new IllegalArgumentException("The two passwords do not match.");
        }
        if (usernameTaken(name)) {
            throw new IllegalArgumentException("That username is already taken, please choose another one.");
        }
        return adminRepository.save(new Admin(name, hash(password)));
    }
}
