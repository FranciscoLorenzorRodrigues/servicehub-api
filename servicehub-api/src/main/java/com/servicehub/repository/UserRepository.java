package com.servicehub.repository;
import com.servicehub.model.User; import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<User,Long> { Optional<User> findByEmailIgnoreCase(String email); boolean existsByEmailIgnoreCase(String email); long countByRoleAndIsActiveTrue(String role); Optional<User> findByEmail(String email); boolean existsByEmail(String email); }
