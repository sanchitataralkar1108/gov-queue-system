package com.govqueue.service;

import com.govqueue.dto.AuthRequest;
import com.govqueue.dto.AuthResponse;
import com.govqueue.dto.RegisterRequest;
import com.govqueue.entity.Role;
import com.govqueue.entity.User;
import com.govqueue.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service managing user authentication, registration and password hashing.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("An account with email " + request.getEmail() + " already exists.");
        }

        // Secure password hashing using BCrypt
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        Role role = request.getRole() != null ? request.getRole() : Role.CITIZEN;

        User user = new User(
                request.getName().trim(),
                request.getEmail().trim().toLowerCase(),
                request.getPhone(),
                hashedPassword,
                role,
                request.getAssignedDeskId()
        );

        User savedUser = userRepository.save(user);

        // Generate simple session token for client authentication
        String token = "TOKEN-" + UUID.randomUUID().toString();

        return new AuthResponse(
                token,
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getAssignedDeskId()
        );
    }

    public AuthResponse login(AuthRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password."));

        // Compare plain password with BCrypt hashed password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        String token = "TOKEN-" + UUID.randomUUID().toString();

        return new AuthResponse(
                token,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getAssignedDeskId()
        );
    }
}
