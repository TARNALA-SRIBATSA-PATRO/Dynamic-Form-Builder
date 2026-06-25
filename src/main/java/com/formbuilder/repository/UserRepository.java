package com.formbuilder.repository;

import com.formbuilder.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// This interface talks to the "users" table in the database.
// We don't write SQL here — Spring Data JPA does it automatically!
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring will automatically generate:
    //   SELECT * FROM users WHERE username = ?
    // We use Optional because the user might NOT exist.
    Optional<User> findByUsername(String username);

    // Check if a username is already taken (for registration)
    boolean existsByUsername(String username);
}
