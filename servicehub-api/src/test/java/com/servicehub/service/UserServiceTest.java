
package com.servicehub.service;

import com.servicehub.exception.InvalidCredentialsException;
import com.servicehub.dto.UserRequestDTO;
import com.servicehub.dto.LoginRequestDTO;
import com.servicehub.model.User;
import com.servicehub.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userRepository);
    }

    @Test
    void deveImpedirCadastroComEmailDuplicado() {

        UserRequestDTO request = new UserRequestDTO(
                "Usuário Teste",
                "teste@example.com",
                "SenhaTeste123!"
        );

        when(userRepository.existsByEmail("teste@example.com"))
                .thenReturn(true);

        Assertions.assertThrows(
                RuntimeException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void deveRejeitarLoginComSenhaIncorreta() {

        User user = new User();
        user.setEmail("teste@example.com");
        user.setPasswordHash(
                new BCryptPasswordEncoder().encode("SenhaCorreta123!")
        );
        user.setIsActive(true);

        when(userRepository.findByEmailIgnoreCase("teste@example.com"))
                .thenReturn(Optional.of(user));

        LoginRequestDTO request = new LoginRequestDTO(
                "teste@example.com",
                "SenhaErrada123!"
        );

        Assertions.assertThrows(
                InvalidCredentialsException.class,
                () -> userService.authenticate(request)
        );
    }
}
