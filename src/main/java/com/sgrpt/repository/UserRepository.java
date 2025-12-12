// src/main/java/com/sgrpt/repository/UserRepository.java
package com.sgrpt.repository;

import com.sgrpt.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Método necesario para cargar el usuario por email (usado para login)
    Optional<User> findByEmail(String email);
}