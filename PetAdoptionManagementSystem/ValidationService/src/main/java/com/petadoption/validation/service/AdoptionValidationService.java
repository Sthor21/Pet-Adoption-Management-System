package com.petadoption.validation.service;

import com.petadoption.contracts.enums.AdoptionRequestStatus;
import com.petadoption.validation.client.AdopterServiceClient;
import com.petadoption.validation.client.AdoptionServiceClient;
import com.petadoption.validation.client.PetServiceClient;
import com.petadoption.validation.config.ValidationConstants;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.contracts.enums.ValidationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdoptionValidationService {

    private final AdoptionServiceClient adoptionServiceClient;
    private final AdopterServiceClient adopterServiceClient;
    private final PetServiceClient petServiceClient;
    private final PetValidationService petValidationService;
    private final AdopterValidationService adopterValidationService;

    /**
     * Validate adoption request
     */
    public ValidationResponse validateAdoptionRequestDto(AdoptionRequestDto request) {
        log.info("Validating adoption request: {}", request);

        ValidationResponse response = ValidationResponse.builder()
                .valid(true)
                .build();

        // Validate adopter exists and is active
        ValidationResponse adopterValidation = adopterValidationService.validateAdopterActive(request.getAdopterId());
        if (!adopterValidation.getErrors().isEmpty()) {
            response.getErrors().addAll(adopterValidation.getErrors());
            return response;
        }

        // Validate pet eligibility
        ValidationResponse petValidation = petValidationService.validatePetEligibility(request.getPetId());
        if (!petValidation.getErrors().isEmpty()) {
            response.getErrors().addAll(petValidation.getErrors());
            response.setValid(false);
            return response;
        }

        // Check max pets per adopter
        if (!checkMaxPetsLimit(request.getAdopterId())) {
            response.addError(ValidationConstants.MAX_PETS_EXCEEDED);
            response.setValid(false);
            return response;
        }

        // Check for duplicate requests
        if (checkDuplicateRequest(request.getAdopterId(), request.getPetId())) {
            response.addError(ValidationConstants.DUPLICATE_ADOPTION_REQUEST);
            response.setValid(false);
            return response;
        }

        return response;
    }

    /**
     * Check if adopter has reached maximum pet limit
     */
    private boolean checkMaxPetsLimit(Long adopterId) {
        try {
            List<AdoptionResponse> adoptions = adoptionServiceClient.getRequestsByAdopter(adopterId);

            if (adoptions == null) {
                return true;
            }

            // Count approved or completed adoptions
            long approvedCount = adoptions.stream()
                    .filter(adoption -> adoption.getStatus()== AdoptionRequestStatus.APPROVED)
                    .count();

            return approvedCount < ValidationConstants.MAX_PETS_PER_ADOPTER;

        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Check for duplicate adoption requests
     */
    private boolean checkDuplicateRequest(Long adopterId, Long petId) {
        try {
            List<AdoptionResponse> adoptions = adoptionServiceClient.getRequestsByAdopter(adopterId);

            if (adoptions == null || adoptions.isEmpty()) {
                return false;
            }

            // Check if there's already a pending or approved request for this pet
            return adoptions.stream()
                    .anyMatch(adoption -> adoption.getPetId().equals(petId) &&
                            ((adoption.getStatus()== AdoptionRequestStatus.PENDING) ||
                            adoption.getStatus()== AdoptionRequestStatus.APPROVED));

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate adoption approval
     */
    public ValidationResponse validateAdoptionApproval(Long petId) {

        ValidationResponse response = ValidationResponse.builder()
                .valid(true)
                .build();

        // Check pet is still eligible
        ValidationResponse petValidation = petValidationService.validatePetEligibility(petId);
        if (!petValidation.getErrors().isEmpty()) {
            response.getErrors().addAll(petValidation.getErrors());
            response.setValid(false);
        }
        return response;
    }
}