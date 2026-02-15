package com.petadoption.validation.service;

import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.validation.client.MedicalServiceClient;
import com.petadoption.validation.config.ValidationConstants;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalValidationService {

    private final MedicalServiceClient medicalServiceClient;

    /**
     * Validate medical/vaccination record
     */
    public ValidationResponse validateVaccinationRecord(VaccinationRecordRequest request) {

        ValidationResponse response = ValidationResponse.builder()
                .valid(true)
                .build();

        if (request.getPetId() == null) {
            response.addError("Pet ID is required");
            response.setValid(false);
            return response;
        }

        if (request.getVaccinationDate() == null) {
            response.addError("Vaccination date is required");
            response.setValid(false);
            return response;
        } else if (request.getVaccinationDate().isAfter(LocalDate.now())) {
            response.addError("Vaccination date cannot be in the future");
            response.setValid(false);
            return response;
        }

        if (request.getAdministeredBy() == null) {
            response.addError("Administered by (vet ID) is required");
            response.setValid(false);
            return response;
        }

        if (request.getVaccineDetails() != null &&
                request.getVaccineDetails().trim().isEmpty()) {
            response.addError("Vaccine details cannot be empty");
            response.setValid(false);
            return response;
        }

        return response;
    }


    /**
     * Validate vaccination status for adoption
     */
    public ValidationResponse validateVaccinationForAdoption(Long petId) {

        ValidationResponse response = ValidationResponse.builder()
                .valid(true)
                .build();

        try {
            VaccinationStatus vaccinationStatus = medicalServiceClient.getVaccinationStatus(petId);

            if (vaccinationStatus == null) {
                response.addError("Unable to determine vaccination status");
                return response;
            }

            // Pet must be fully vaccinated for adoption
            if (vaccinationStatus != VaccinationStatus.UP_TO_DATE && vaccinationStatus != VaccinationStatus.DUE_SOON) {
                response.addError(ValidationConstants.PET_NOT_VACCINATED +
                        " (Current status: " + vaccinationStatus + ")");
                response.setValid(false);
                return response;
            }
        } catch (Exception e) {
            response.addError("Unable to validate vaccination status");
            response.setValid(false);
            return response;
        }
        return response;
    }

    /**
     * Validate health clearance for adoption
     */
    public ValidationResponse validateHealthClearance(Long petId) {

        ValidationResponse response = ValidationResponse.builder()
                .valid(true)
                .build();

        // Check Health status
        ValidationResponse vaccinationValidation = validateVaccinationForAdoption(petId);
        if (!vaccinationValidation.getErrors().isEmpty()) {
            response.getErrors().addAll(vaccinationValidation.getErrors());
            response.setValid(false);
        }

        return response;
    }
}