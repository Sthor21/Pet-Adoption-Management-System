package com.petadoption.security.dto;

import com.petadoption.contracts.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long userId;
    private String username;
    private String email;
    private String fullName;
    private Role role;
    private Long expiresIn; // milliseconds

    // Optional - service links
    private Long adopterId;
    private Long volunteerId;
    private Long vetId;
}