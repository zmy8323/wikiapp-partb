package com.bit235.wikiapp.service;

import com.bit235.wikiapp.model.Admin;
import com.bit235.wikiapp.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
}
