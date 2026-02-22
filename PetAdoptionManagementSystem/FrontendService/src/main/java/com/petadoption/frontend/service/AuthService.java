package com.petadoption.frontend.service;

import com.petadoption.frontend.dto.AuthDtoClasses.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private final RestTemplate restTemplate;

    @Value("${app.gateway.url}")
    private String gatewayUrl;

    /**
     * POST /auth/login  → returns JWT token + user info
     */
    public JwtResponse login(String username, String password) {
        String url = gatewayUrl + "/auth/login";

        LoginRequest request = new LoginRequest(username, password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<LoginRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<JwtResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, JwtResponse.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.Unauthorized e) {
            log.warn("Login failed for user: {}", username);
            throw new RuntimeException("Invalid username or password.");
        } catch (HttpClientErrorException e) {
            log.error("Login error: {}", e.getMessage());
            throw new RuntimeException("Login failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Could not connect to Security Service: {}", e.getMessage());
            throw new RuntimeException("Could not connect to authentication server. Please try again.");
        }
    }

    /**
     * POST /auth/register → registers new user with role
     */
    public JwtResponse register(RegisterRequest registerRequest) {
        String url = gatewayUrl + "/auth/register";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<RegisterRequest> entity = new HttpEntity<>(registerRequest, headers);

        try {
            ResponseEntity<JwtResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, JwtResponse.class
            );
            return response.getBody();
        } catch (HttpClientErrorException.Conflict e) {
            throw new RuntimeException("Username or email already exists.");
        } catch (HttpClientErrorException.BadRequest e) {
            throw new RuntimeException("Invalid registration data: " + e.getResponseBodyAsString());
        } catch (HttpClientErrorException e) {
            throw new RuntimeException("Registration failed: " + e.getMessage());
        } catch (Exception e) {
            log.error("Registration error: {}", e.getMessage());
            throw new RuntimeException("Could not connect to authentication server. Please try again.");
        }
    }
}