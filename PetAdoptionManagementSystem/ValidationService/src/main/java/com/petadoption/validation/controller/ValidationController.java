package com.petadoption.validation.controller;

import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.request.PetValidationRequest;
import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.validation.service.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/validation-service")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    @PostMapping("/pet")
    public ValidationResponse validatePet(@RequestBody PetValidationRequest request) {
        return validationService.validatePet(request);
    }

    @PostMapping("/adopter")
    public ValidationResponse validateAdopter(@RequestBody AdopterResponse request) {
        return validationService.validateAdopter(request);
    }

    @GetMapping("/adopter/{adopterId}")
    public ValidationResponse validateAdopterExists(@PathVariable Long adopterId) {
        return validationService.validateAdopterExist(adopterId);
    }

    @PostMapping("/adoption")
    public ValidationResponse validateAdoption(@RequestBody AdoptionRequestDto request) {
        return validationService.validateAdoption(request);
    }

    @GetMapping("/adoption/eligibility/{petId}")
    public ValidationResponse validateAdoptionEligibility(@PathVariable Long petId) {
        return validationService.validateAdoptionEligibility(petId);
    }

    @PostMapping("/medical")
    public ValidationResponse validateMedical(@RequestBody VaccinationRecordRequest request) {
        return validationService.validateMedical(request);
    }

    @GetMapping("/health/{petId}")
    public ValidationResponse validateHealthClearance(@PathVariable Long petId) {
        return validationService.validateHealthCLearance(petId);
    }
}
