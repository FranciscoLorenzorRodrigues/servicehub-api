
package com.servicehub.service;

import com.servicehub.dto.UserRequestDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import com.servicehub.model.User;
import com.servicehub.dto.LoginRequestDTO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.mockito.Mockito.*;
import com.servicehub.repository.UserRepository;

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

        when(userRepository.findByEmail("teste@example.com"))
                .thenReturn(Optional.of(user));

        LoginRequestDTO request = new LoginRequestDTO(
                "teste@example.com",
                "SenhaErrada123!"
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> userService.authenticate(request)
        );
    }

}
