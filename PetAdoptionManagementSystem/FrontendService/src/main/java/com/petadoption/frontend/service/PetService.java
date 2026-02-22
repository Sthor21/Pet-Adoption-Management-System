package com.petadoption.frontend.service;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PetService {

    private final ApiService api;

    public JsonNode getAllPets(int page, int size, HttpSession session) {
        return api.get("/pet-service?page=" + page + "&size=" + size, session, JsonNode.class);
    }

    public JsonNode getPetById(Long petId, HttpSession session) {
        return api.get("/pet-service/" + petId, session, JsonNode.class);
    }

    public JsonNode createPet(Map<String, Object> petRequest, HttpSession session) {
        return api.post("/pet-service", petRequest, session, JsonNode.class);
    }

    public JsonNode updatePet(Long petId, Map<String, Object> petRequest, HttpSession session) {
        return api.put("/pet-service/" + petId, petRequest, session, JsonNode.class);
    }

    public JsonNode getPetsByAdoptionStatus(String status, int page, int size, HttpSession session) {
        return api.get("/pet-service/filter/adoption/" + status + "?page=" + page + "&size=" + size, session, JsonNode.class);
    }

    public JsonNode updateAdoptionStatus(Long petId, String status, HttpSession session) {
        return api.patch("/pet-service/" + petId + "/adoption-status?adoptionStatus=" + status, null, session, JsonNode.class);
    }
}