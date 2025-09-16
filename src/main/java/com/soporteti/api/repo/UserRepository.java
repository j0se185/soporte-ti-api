package com.soporteti.api.repo;

import com.soporteti.api.model.Role;
import com.soporteti.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // login
    Optional<User> findByUsername(String username);

    // auth por token (lo usa AuthService.getUserByToken)
    Optional<User> findByApiToken(String apiToken);

    // listados por rol (p.ej. TECH, ADMIN, USER)
    List<User> findByRole(Role role);
}
