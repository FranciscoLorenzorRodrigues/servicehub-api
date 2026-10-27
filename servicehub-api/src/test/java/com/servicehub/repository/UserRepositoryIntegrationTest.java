
package com.servicehub.repository;

import com.servicehub.repository.UserRepository;
import com.servicehub.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
class UserRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15");

    @Autowired
    private UserRepository userRepository;

    @Test
    void deveSalvarEConsultarUsuarioNoBanco() {

        User user = new User();
        user.setFullName("Usuário Integração");
        user.setEmail("integracao@example.com");
        user.setPasswordHash("hash-teste");
        user.setRole("CLIENT");
        user.setIsActive(true);

        User salvo = userRepository.saveAndFlush(user);

        assertNotNull(salvo.getId());

        User encontrado = userRepository.findById(salvo.getId())
                .orElseThrow();

        assertEquals("integracao@example.com", encontrado.getEmail());
    }
}
