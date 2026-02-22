package com.petadoption.frontend.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiService {

    private final RestTemplate restTemplate;
    private final SessionUserService sessionUserService;

    @Value("${app.gateway.url}")
    private String gatewayUrl;

    public HttpHeaders authHeaders(HttpSession session) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String token = sessionUserService.getToken(session);
        if (token != null) headers.setBearerAuth(token);
        System.out.println("TOKEN USED: " + token);
        return headers;
    }

    public <T> T get(String path, HttpSession session, Class<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.GET,
                    new HttpEntity<>(authHeaders(session)), responseType);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("GET {} failed: {}", path, e.getMessage());
            throw new RuntimeException(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("GET {} error: {}", path, e.getMessage());
            throw new RuntimeException("Service unavailable: " + e.getMessage());
        }
    }

    public <T> T get(String path, HttpSession session, ParameterizedTypeReference<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.GET,
                    new HttpEntity<>(authHeaders(session)), responseType);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("GET {} failed: {}", path, e.getMessage());
            throw new RuntimeException(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("GET {} error: {}", path, e.getMessage());
            throw new RuntimeException("Service unavailable: " + e.getMessage());
        }
    }

    public <T> T post(String path, Object body, HttpSession session, Class<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.POST,
                    new HttpEntity<>(body, authHeaders(session)), responseType);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("POST {} failed: {}", path, e.getMessage());
            throw new RuntimeException(e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("POST {} error: {}", path, e.getMessage());
            throw new RuntimeException("Service unavailable: " + e.getMessage());
        }
    }

    public <T> T put(String path, Object body, HttpSession session, Class<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.PUT,
                    new HttpEntity<>(body, authHeaders(session)), responseType);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("PUT {} failed: {}", path, e.getMessage());
            throw new RuntimeException(e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Service unavailable: " + e.getMessage());
        }
    }

    public <T> T patch(String path, Object body, HttpSession session, Class<T> responseType) {
        try {
            ResponseEntity<T> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.PATCH,
                    new HttpEntity<>(body, authHeaders(session)), responseType);
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("PATCH {} failed: {}", path, e.getMessage());
            throw new RuntimeException(e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Service unavailable: " + e.getMessage());
        }
    }

    public byte[] getBytes(String path, HttpSession session) {
        HttpHeaders headers = authHeaders(session);
        headers.setAccept(List.of(MediaType.APPLICATION_PDF));
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    gatewayUrl + path, HttpMethod.GET,
                    new HttpEntity<>(headers), byte[].class);
            return response.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Failed to download file: " + e.getMessage());
        }
    }
}