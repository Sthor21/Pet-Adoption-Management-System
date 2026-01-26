package com.petadoption.adopter.client;

import com.petadoption.adopter.dto.response.AdoptionHistorySummary;
import com.petadoption.adopter.dto.response.AdoptionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "AdoptionService", url = "${adoption.service.url:http://localhost:8083}")
public interface AdoptionServiceClient {

    /**
     * Get adoption history summary for an adopter
     * This endpoint needs to be created in Adoption Service
     */
    @GetMapping("/adopter/{adopterId}")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByAdopter(@PathVariable Long adopterId);
    @PatchMapping("adoption-service/{requestId}/cancel")
    public ResponseEntity<?> cancelAdoptionRequest(
            @PathVariable Long requestId,
            @RequestParam Long adopterId);
}