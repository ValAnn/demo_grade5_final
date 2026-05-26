package com.example.demo.services;

import com.example.demo.dto.UserDTO;
import com.example.demo.entities.User;
import com.example.demo.mappers.UserMapper;
import com.example.demo.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toDto).toList();
    }

    public UserDTO getUserById(Long id) {
        return userMapper.toDto(userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден")));
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    public void saveUser(UserDTO userDTO) {
        User user = userDTO.getId() == null ? new User() : userRepository.findById(userDTO.getId()).orElse(new User());
        user.setId(userDTO.getId());
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        user.setRole(userDTO.getRole() == null || userDTO.getRole().isBlank() ? "ROLE_USER" : userDTO.getRole());
        userRepository.save(user);
    }

    public void register(UserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже есть");
        }
        userDTO.setRole("ROLE_USER");
        saveUser(userDTO);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
