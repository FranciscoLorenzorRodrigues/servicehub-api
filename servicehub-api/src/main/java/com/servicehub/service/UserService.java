package com.servicehub.service;

import com.servicehub.exception.ResourceNotFoundException;
import com.servicehub.model.User;
import com.servicehub.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("E-mail já cadastrado no sistema!");
        }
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
}