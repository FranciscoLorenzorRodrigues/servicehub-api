package com.servicehub.service;

import com.servicehub.exception.ResourceNotFoundException;
import com.servicehub.model.User;
import com.servicehub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.servicehub.dto.UserRequestDTO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;
import com.servicehub.dto.LoginRequestDTO;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public User createUser(UserRequestDTO request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("E-mail já cadastrado no sistema!");
        }

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(email);

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPasswordHash(encoder.encode(request.password()));

        user.setRole("CLIENT");
        user.setIsActive(true);

        return userRepository.save(user);
    }


    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
    }
    // Método para Atualizar
    public User updateUser(Long id, User userUpdated) {
        User existingUser = findById(id); // Garante que o usuário existe, senão dá erro 404/exceção

        existingUser.setFullName(userUpdated.getFullName());
        existingUser.setEmail(userUpdated.getEmail());

        return userRepository.save(existingUser);
    }

    // Método para Deletar
    public void deleteUser(Long id) {
        User user = findById(id); // Garante que o usuário existe
        userRepository.delete(user);
    }

    public User authenticate(LoginRequestDTO request) {
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Credenciais inválidas"));

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        if (!Boolean.TRUE.equals(user.getIsActive())
                || !encoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }

        return user;
    }

}