package com.petadoption.adopter.Services;
import com.petadoption.contracts.dtos.request.AdopterRegistrationRequest;
import com.petadoption.contracts.dtos.request.AdopterUpdateRequest;
import com.petadoption.contracts.dtos.request.PreferenceUpdateRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.enums.AdopterStatus;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface AdopterService {

    /**
     * Register a new adopter
     * Validates:
     * - Email is unique
     * - All required fields are present
     */
    AdopterResponse registerAdopter(AdopterRegistrationRequest request);

    /**
     * Get adopter by ID
     * Enriches with adoption history from Adoption Service
     */
    AdopterResponse getAdopterById(Long adopterId);

    /**
     * Get adopter by email
     */
    AdopterResponse getAdopterByEmail(String email);

    /**
     * Get adopter by user ID (from Security Service)
     */
    AdopterResponse getAdopterByUserId(Long userId);

    /**
     * Get all adopters
     */
    Page<AdopterResponse> getAllAdopters(int page, int size);

    /**
     * Get adopters by status
     */
    Page<AdopterResponse> getAdoptersByStatus(AdopterStatus status,int page, int size);

    /**
     * Get adopters registered by specific volunteer
     */
    Page<AdopterResponse> getAdoptersByVolunteer(Long volunteerId,int page, int size);

    /**
     * Get adopters registered within date range
     */
    Page<AdopterResponse> getAdoptersByDateRange(LocalDate startDate, LocalDate endDate,int page, int size);

    /**
     * Search adopters by name
     */
    List<AdopterResponse> searchAdoptersByName(String name);

    /**
     * Get active adopters with specific pet preference
     */
    Page<AdopterResponse> getAdoptersByPreference(String petType,int page, int size);

    /**
     * Update adopter details
     */
    AdopterResponse updateAdopter(Long adopterId, AdopterUpdateRequest request);

    /**
     * Update only preferences
     */
    AdopterResponse updatePreferences(Long adopterId, PreferenceUpdateRequest request);

    /**
     * Deactivate adopter (soft delete)
     * Checks if adopter has pending adoption requests
     */
    AdopterResponse deactivateAdopter(Long adopterId);

    /**
     * Reactivate adopter
     */
    AdopterResponse activateAdopter(Long adopterId);

    /**
     * Blacklist adopter
     * Auto-rejects all pending adoption requests
     */
    AdopterResponse blacklistAdopter(Long adopterId, String reason);

    /**
     * Check if adopter is active and can submit adoption requests
     */
    boolean isAdopterActive(Long adopterId);
}