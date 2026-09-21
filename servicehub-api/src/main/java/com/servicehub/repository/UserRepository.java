package com.servicehub.repository;

import com.servicehub.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // O Spring Data JPA cria a consulta SQL para buscar pelo e-mail automaticamente
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}