package com.petadoption.security.service;

import com.petadoption.security.dto.AuthResponse;
import com.petadoption.security.dto.LoginRequest;
import com.petadoption.security.dto.RegisterRequest;
import com.petadoption.security.dto.TokenValidationResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    TokenValidationResponse validateToken(String token);

    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);
}