package com.maxfit.maxfit.services;

import com.maxfit.maxfit.DTO.LoginRequest;
import com.maxfit.maxfit.DTO.LoginResponse;
import com.maxfit.maxfit.Entity.User;
import com.maxfit.maxfit.Repository.UserRepository;

import java.util.Optional;

import com.maxfit.maxfit.DTO.LoginRequest;
import com.maxfit.maxfit.DTO.LoginResponse;
import com.maxfit.maxfit.Entity.User;
import com.maxfit.maxfit.Repository.UserRepository;


import com.maxfit.maxfit.auth.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class loginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public loginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    public LoginResponse login(LoginRequest req) {
        // Defensive trim for email
        String email = req.getEmail() == null ? null : req.getEmail().trim();

        // 1. Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        // 2. Validate password (BCrypt)
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // 3. Determine role string (ensure it's a String, not an id)
        //    If your User stores role name (e.g. "USER") use getRole();
        //    if it stores a numeric roleId, convert or map to role string.
        String role = (user.getRoleId() != null) ? user.getRoleId() : "USER";
        // If your entity has getRoleId(), convert it accordingly:
        // String role = mapRoleIdToName(user.getRoleId());

        // 4. Generate JWT (subject=email, claim role, claim uid)
        String token = jwtUtils.generateToken(user.getEmail(), role, user.getId());

        // 5. Build and return login response
        return new LoginResponse(token, user.getId(), user.getEmail());
    }
}