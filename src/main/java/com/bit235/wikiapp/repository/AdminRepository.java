package com.bit235.wikiapp.repository;

import com.bit235.wikiapp.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Reads and writes the admins table. */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /** Usernames are compared without regard to letter case. */
    Optional<Admin> findByUsernameIgnoreCase(String username);
}
