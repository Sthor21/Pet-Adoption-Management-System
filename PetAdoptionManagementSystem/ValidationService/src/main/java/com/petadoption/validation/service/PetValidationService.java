package com.petadoption.validation.service;

import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.validation.client.PetServiceClient;
import com.petadoption.validation.config.ValidationConstants;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.contracts.dtos.request.PetValidationRequest;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetValidationService {

    private final PetServiceClient petServiceClient;

    public ValidationResponse validatePet(PetValidationRequest request) {

        ValidationResponse response = new ValidationResponse();

        // Age
        if (request.getAgeInMonths() == null ||
                (request.getAgeInMonths()/12) < ValidationConstants.MIN_PET_AGE ||
                (request.getAgeInMonths()/12) > ValidationConstants.MAX_PET_AGE) {
            response.addError(ValidationConstants.INVALID_PET_AGE);
        }

        // Name
        if (isBlank(request.getPetName())) {
            response.addError("Pet name is required");
        }

        // Breed
        if (isBlank(request.getPetBreed())) {
            response.addError("Pet breed is required");
        }

        return response;
    }

    public ValidationResponse validatePetEligibility(Long petId) {

        ValidationResponse response = new ValidationResponse();

        try {
            PetResponse pet = petServiceClient.getPetById(petId);

            if (pet == null) {
                response.addError("Pet not found");
                return response;
            }

            if (pet.getAdoptionStatus()!= AdoptionStatus.AVAILABLE) {
                response.addError(ValidationConstants.PET_NOT_AVAILABLE);
            }

            if (pet.getVaccinationStatus()!= VaccinationStatus.UP_TO_DATE) {
                response.addError(ValidationConstants.PET_NOT_VACCINATED);
            }

            if (pet.getHealthStatus()== HealthStatus.CHRONIC) {
                response.addError("Pet health not suitable for adoption");
            }

        } catch (Exception e) {
            response.addError("Unable to validate pet eligibility");
        }

        return response;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}