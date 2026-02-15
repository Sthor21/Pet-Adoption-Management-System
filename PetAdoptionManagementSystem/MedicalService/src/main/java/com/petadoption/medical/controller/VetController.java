package com.petadoption.medical.controller;

import com.petadoption.contracts.dtos.request.VetRequest;
import com.petadoption.contracts.dtos.response.VetResponse;
import com.petadoption.contracts.enums.VetStatus;
import com.petadoption.medical.service.VetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/medical-service/vets")
public class VetController {

    private final VetService vetService;

    @Autowired
    public VetController(VetService vetService) {
        this.vetService = vetService;
    }

    /**
     * Create a new vet
     * POST /medical-service/vets
     */
    @PostMapping
    public ResponseEntity<VetResponse> createVet(@Valid @RequestBody VetRequest request) {
        VetResponse response = vetService.createVet(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get a vet by ID
     * GET /medical-service/vets/{vetId}
     */
    @GetMapping("/{vetId}")
    public ResponseEntity<VetResponse> getVetById(@PathVariable Long vetId) {
        VetResponse response = vetService.getVetById(vetId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all vets
     * GET /medical-service/vets
     */
    @GetMapping
    public ResponseEntity<List<VetResponse>> getAllVets() {
        List<VetResponse> vets = vetService.getAllVets();
        return ResponseEntity.ok(vets);
    }

    /**
     * Get vets filtered by status
     * GET /medical-service/vets/by-status?status=ACTIVE
     */
    @GetMapping("/by-status")
    public ResponseEntity<List<VetResponse>> getVetsByStatus(@RequestParam VetStatus status) {
        List<VetResponse> vets = vetService.getVetsByStatus(status);
        return ResponseEntity.ok(vets);
    }

    /**
     * Get vets filtered by specialization
     * GET /medical-service/vets/by-specialization?specialization=Cardiology
     */
    @GetMapping("/by-specialization")
    public ResponseEntity<List<VetResponse>> getVetsBySpecialization(
            @RequestParam String specialization) {
        List<VetResponse> vets = vetService.getVetsBySpecialization(specialization);
        return ResponseEntity.ok(vets);
    }

    /**
     * Full update of a vet
     * PUT /medical-service/vets/{vetId}
     */
    @PutMapping("/{vetId}")
    public ResponseEntity<VetResponse> updateVet(
            @PathVariable Long vetId,
            @Valid @RequestBody VetRequest request) {
        VetResponse response = vetService.updateVet(vetId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Partial update - change vet status only
     * PATCH /medical-service/vets/{vetId}/status
     * Body: {"status": "INACTIVE"}
     */
    @PatchMapping("/{vetId}/status")
    public ResponseEntity<VetResponse> updateVetStatus(
            @PathVariable Long vetId,
            @RequestBody Map<String, String> updates) {

        if (!updates.containsKey("status")) {
            throw new IllegalArgumentException("Field 'status' is required");
        }

        VetStatus status;
        try {
            status = VetStatus.valueOf(updates.get("status").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status value: " + updates.get("status"));
        }

        VetResponse response = vetService.updateVetStatus(vetId, status);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a vet
     * DELETE /medical-service/vets/{vetId}
     */
    @DeleteMapping("/{vetId}")
    public ResponseEntity<Void> deleteVet(@PathVariable Long vetId) {
        vetService.deleteVet(vetId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}