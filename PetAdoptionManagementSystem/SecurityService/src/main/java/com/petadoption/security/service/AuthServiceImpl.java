package com.petadoption.security.service;

import com.petadoption.contracts.enums.Role;
import com.petadoption.security.dto.AuthResponse;
import com.petadoption.security.dto.LoginRequest;
import com.petadoption.security.dto.RegisterRequest;
import com.petadoption.security.dto.TokenValidationResponse;
import com.petadoption.security.entity.User;
import com.petadoption.security.repository.UserRepository;
import com.petadoption.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Validate username and email uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole());
        user.setEnabled(true);
        user.setAccountNonLocked(true);

        // Set service-specific IDs if provided
        user.setAdopterId(request.getAdopterId());
        user.setVolunteerId(request.getVolunteerId());
        user.setVetId(request.getVetId());

        // Save user
        user = userRepository.save(user);

        // Generate token
        String token = jwtUtil.generateToken(user);

        log.info("User registered successfully: {}", user.getUsername());

        // Build response
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .expiresIn(jwtUtil.getExpirationTime())
                .adopterId(user.getAdopterId())
                .volunteerId(user.getVolunteerId())
                .vetId(user.getVetId())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("User login attempt: {}", request.getUsername());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Get user details
            User user = (User) authentication.getPrincipal();

            // Generate token
            String token = jwtUtil.generateToken(user);

            log.info("User logged in successfully: {}", user.getUsername());

            // Build response
            return AuthResponse.builder()
                    .token(token)
                    .type("Bearer")
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole())
                    .expiresIn(jwtUtil.getExpirationTime())
                    .adopterId(user.getAdopterId())
                    .volunteerId(user.getVolunteerId())
                    .vetId(user.getVetId())
                    .build();

        } catch (AuthenticationException e) {
            log.error("Authentication failed for user: {}", request.getUsername());
            throw new IllegalArgumentException("Invalid username or password");
        }
    }

    @Override
    public TokenValidationResponse validateToken(String token) {
        try {
            // Remove "Bearer " prefix if present
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }

            // Validate token
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                Long userId = jwtUtil.extractUserId(token);
                String roleStr = jwtUtil.extractRole(token);
                Role role = Role.valueOf(roleStr);

                return TokenValidationResponse.builder()
                        .valid(true)
                        .username(username)
                        .userId(userId)
                        .role(role)
                        .message("Token is valid")
                        .build();
            } else {
                return TokenValidationResponse.builder()
                        .valid(false)
                        .message("Token is invalid or expired")
                        .build();
            }
        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return TokenValidationResponse.builder()
                    .valid(false)
                    .message("Token validation failed: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public Boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public Boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}