    package com.petadoption.validation.service;

    import com.petadoption.contracts.dtos.response.AdopterResponse;
    import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
    import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
    import com.petadoption.contracts.dtos.request.PetValidationRequest;
    import com.petadoption.contracts.dtos.response.ValidationResponse;
    import lombok.RequiredArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.stereotype.Service;

    @Service
    @RequiredArgsConstructor
    @Slf4j
    public class ValidationService {

        private final PetValidationService petValidationService;
        private final AdopterValidationService adopterValidationService;
        private final AdoptionValidationService adoptionValidationService;
        private final MedicalValidationService medicalValidationService;

        /**
         * Validate pet data
         */
        public ValidationResponse validatePet(PetValidationRequest request) {
            return petValidationService.validatePet(request);
        }

        /**
         * Validate adopter data
         */
        public ValidationResponse validateAdopter(AdopterResponse request) {
            return adopterValidationService.validateAdopter(request);
        }

        public ValidationResponse validateAdopterExist(Long adopterId) {
            return adopterValidationService.validateAdopterExists(adopterId);
        }

        /**
         * Validate adoption request
         */
        public ValidationResponse validateAdoption(AdoptionRequestDto request) {
            return adoptionValidationService.validateAdoptionRequestDto(request);
        }

        public ValidationResponse validateAdoptionEligibility(Long petId) {
            return adoptionValidationService.validateAdoptionApproval(petId);
        }

        /**
         * Validate medical/vaccination record
         */
        public ValidationResponse validateMedical(VaccinationRecordRequest request) {
            return medicalValidationService.validateVaccinationRecord(request);
        }

        public ValidationResponse validateHealthCLearance(Long petId) {
            return medicalValidationService.validateHealthClearance(petId);
        }
    }