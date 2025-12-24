package com.maxfit.maxfit.services;



import com.maxfit.maxfit.DTO.AuthResponse;
import com.maxfit.maxfit.DTO.RegisterRequest;
import com.maxfit.maxfit.Entity.User;
import com.maxfit.maxfit.Repository.UserRepository;
import com.maxfit.maxfit.auth.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        // 1. Validate duplicate email
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        // 2. Create user (hash password)
        User u = new User();
        u.setUsername(req.getName());
        u.setEmail(req.getEmail());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setRoleId("USER"); // default role

        User saved = userRepository.save(u);

        // 3. Return safe DTO (no password)
        return new AuthResponse(saved.getId(), saved.getEmail(), "User registered");
    }
}

