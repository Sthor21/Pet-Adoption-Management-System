package com.petadoption.frontend.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdoptionService {

    private final ApiService api;

    public JsonNode getAllPending(HttpSession session) {
        return api.get("/adoption-service/pending", session, JsonNode.class);
    }

    public JsonNode getByStatus(String status, HttpSession session) {
        return api.get("/adoption-service/status/" + status, session, JsonNode.class);
    }

    public JsonNode getByAdopter(Long adopterId, HttpSession session) {
        return api.get("/adoption-service/adopter/" + adopterId, session, JsonNode.class);
    }

    public JsonNode getById(Long requestId, HttpSession session) {
        return api.get("/adoption-service/" + requestId, session, JsonNode.class);
    }

    public JsonNode submitRequest(Map<String, Object> request, HttpSession session) {
        return api.post("/adoption-service", request, session, JsonNode.class);
    }

    // Approve or reject: PATCH /adoption-service/{id}/process?vetId=1
    public JsonNode processRequest(Long requestId, Long vetId, Map<String, Object> approvalRequest, HttpSession session) {
        return api.patch("/adoption-service/" + requestId + "/process?vetId=" + vetId,
                approvalRequest, session, JsonNode.class);
    }

    // Cancel: PATCH /adoption-service/{id}/cancel?adopterId=1
    public JsonNode cancelRequest(Long requestId, Long adopterId, HttpSession session) {
        return api.patch("/adoption-service/" + requestId + "/cancel?adopterId=" + adopterId,
                null, session, JsonNode.class);
    }
}