package com.petadoption.adoption.service;
import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.request.ApprovalRequest;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.contracts.enums.AdoptionRequestStatus;
import java.time.LocalDate;
import java.util.List;

public interface AdoptionService {

    /**
     * Submit a new adoption request
     * Validates:
     * - Pet exists and is AVAILABLE
     * - Pet is medically fit for adoption
     * - Adopter hasn't already requested this pet
     */
    AdoptionResponse submitAdoptionRequest(AdoptionRequestDto request);

    /**
     * Get adoption request by ID
     */
    AdoptionResponse getAdoptionRequestById(Long requestId);

    /**
     * Get all adoption requests by adopter
     */
    List<AdoptionResponse> getAdoptionRequestsByAdopter(Long adopterId);

    /**
     * Get all adoption requests for a specific pet
     */
    List<AdoptionResponse> getAdoptionRequestsByPet(Long petId);

    /**
     * Get all adoption requests by status
     */
    List<AdoptionResponse> getAdoptionRequestsByStatus(AdoptionRequestStatus status);

    /**
     * Get all pending requests (for admin review)
     */
    List<AdoptionResponse> getAllPendingRequests();

    /**
     * Get adoption requests by volunteer
     */
    List<AdoptionResponse> getAdoptionRequestsByVolunteer(Long volunteerId);

    /**
     * Get adoption requests by date range
     */
    List<AdoptionResponse> getAdoptionRequestsByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * Approve or reject adoption request
     * If approved:
     * - Updates pet status to ADOPTED
     * - Generates health certificate
     * - Sends notification to adopter
     */
    AdoptionResponse processAdoptionRequest(Long requestId, ApprovalRequest approval,Long vetId);

    /**
     * Cancel adoption request (by adopter)
     */
    AdoptionResponse cancelAdoptionRequest(Long requestId, Long adopterId);
    /**
     * Check if pet is eligible for adoption
     */
    boolean isPetEligibleForAdoption(Long petId);
}
