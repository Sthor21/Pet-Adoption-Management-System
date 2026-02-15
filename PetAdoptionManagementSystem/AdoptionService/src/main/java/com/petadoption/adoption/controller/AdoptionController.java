package com.petadoption.adoption.controller;

import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.request.ApprovalRequest;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.contracts.enums.AdoptionRequestStatus;
import com.petadoption.adoption.service.AdoptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/adoption-service")
@RequiredArgsConstructor
public class AdoptionController {

    private final AdoptionService adoptionService;

    // --- CREATE ---

    @PostMapping
    public ResponseEntity<AdoptionResponse> submitAdoptionRequest(@Valid @RequestBody AdoptionRequestDto request) {
        AdoptionResponse response = adoptionService.submitAdoptionRequest(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // --- READ (Single) ---

    @GetMapping("/{requestId}")
    public ResponseEntity<AdoptionResponse> getAdoptionRequestById(@PathVariable Long requestId) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestById(requestId));
    }

    // --- READ (Lists/Filters) ---

    @GetMapping("/adopter/{adopterId}")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByAdopter(@PathVariable Long adopterId) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestsByAdopter(adopterId));
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByPet(@PathVariable Long petId) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestsByPet(petId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByStatus(@PathVariable AdoptionRequestStatus status) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestsByStatus(status));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<AdoptionResponse>> getAllPendingRequests() {
        return ResponseEntity.ok(adoptionService.getAllPendingRequests());
    }

    @GetMapping("/volunteer/{volunteerId}")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByVolunteer(@PathVariable Long volunteerId) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestsByVolunteer(volunteerId));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<AdoptionResponse>> getRequestsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(adoptionService.getAdoptionRequestsByDateRange(startDate, endDate));
    }

    // --- UTILITY ---

    @GetMapping("/pet/{petId}/eligibility")
    public ResponseEntity<Boolean> checkPetEligibility(@PathVariable Long petId) {
        boolean isEligible = adoptionService.isPetEligibleForAdoption(petId);
        return ResponseEntity.ok(isEligible);
    }

    // --- STATE CHANGES (Process/Cancel) ---

    /**
     * Endpoint for admins/volunteers to Approve or Reject a request.
     * Requires a 'vetId' param because the service generates a certificate upon approval.
     */
    @PatchMapping("/{requestId}/process")
    public ResponseEntity<?> processAdoptionRequest(
            @PathVariable Long requestId,
            @RequestBody @Valid ApprovalRequest approvalRequest,
            @RequestParam Long vetId) {

        try {
            AdoptionResponse response = adoptionService.processAdoptionRequest(requestId, approvalRequest, vetId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred processing the request");
        }
    }

    /**
     * Endpoint for an Adopter to cancel their own request.
     */
    @PatchMapping("/{requestId}/cancel")
    public ResponseEntity<?> cancelAdoptionRequest(
            @PathVariable Long requestId,
            @RequestParam Long adopterId) {

        try {
            AdoptionResponse response = adoptionService.cancelAdoptionRequest(requestId, adopterId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}