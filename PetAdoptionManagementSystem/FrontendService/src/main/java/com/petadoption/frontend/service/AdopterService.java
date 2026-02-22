package com.petadoption.frontend.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdopterService {

    private final ApiService api;

    public JsonNode getAllAdopters(int page, int size, HttpSession session) {
        return api.get("/adopter-service?page=" + page + "&size=" + size, session, JsonNode.class);
    }

    public JsonNode getAdopterById(Long adopterId, HttpSession session) {
        return api.get("/adopter-service/" + adopterId, session, JsonNode.class);
    }

    public JsonNode getAdopterByUserId(Long userId, HttpSession session) {
        return api.get("/adopter-service/user/" + userId, session, JsonNode.class);
    }

    public JsonNode registerAdopter(Map<String, Object> request, HttpSession session) {
        return api.post("/adopter-service/register", request, session, JsonNode.class);
    }

    public JsonNode updateAdopter(Long adopterId, Map<String, Object> request, HttpSession session) {
        return api.put("/adopter-service/" + adopterId, request, session, JsonNode.class);
    }
}