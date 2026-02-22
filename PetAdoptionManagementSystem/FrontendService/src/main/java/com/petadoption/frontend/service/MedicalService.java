package com.petadoption.frontend.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedicalService {

    private final ApiService api;

    // Vaccination records
    public JsonNode getVaccinationsByPet(Long petId, HttpSession session) {
        return api.get("/api/vaccination-records/pet/" + petId, session, JsonNode.class);
    }

    public JsonNode createVaccinationRecord(Map<String, Object> request, HttpSession session) {
        return api.post("/api/vaccination-records", request, session, JsonNode.class);
    }

    public JsonNode getVaccinationStatus(Long petId, HttpSession session) {
        return api.get("/api/vaccination-records/pet/" + petId + "/status", session, JsonNode.class);
    }

    // Medical records
    public JsonNode getMedicalRecordsByPet(Long petId, HttpSession session) {
        return api.get("/medical-service/medical-records/pet/" + petId, session, JsonNode.class);
    }

    // Vets
    public JsonNode getAllVets(HttpSession session) {
        return api.get("/medical-service/vets", session, JsonNode.class);
    }

    // Health certificate PDF (returns byte[])
    public byte[] generateCertificate(Long petId, Long vetId, HttpSession session) {
        return api.getBytes("/medical-service/health-certificates/generate/" + petId + "?vetId=" + vetId, session);
    }
}