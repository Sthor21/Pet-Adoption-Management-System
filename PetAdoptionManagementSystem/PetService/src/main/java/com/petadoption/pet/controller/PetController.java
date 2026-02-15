package com.petadoption.pet.controller;

import com.petadoption.contracts.dtos.request.PetRequest;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.pet.service.PetService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pet-service")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<PetResponse> createPet(@RequestBody PetRequest petRequest) {
        PetResponse response = petService.createPet(petRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{petId}")
    public ResponseEntity<PetResponse> getPetById(@PathVariable Long petId) {
        PetResponse response = petService.getPetById(petId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{petId}")
    public ResponseEntity<PetResponse> updatePet(
            @PathVariable Long petId,
            @RequestBody PetRequest petRequest) {
        PetResponse response = petService.updatePet(petId, petRequest);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{petId}")
    public ResponseEntity<Void> deletePet(@PathVariable Long petId) {
        petService.deletePet(petId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{petId}/adoption-status")
    public ResponseEntity<PetResponse> updateAdoptionStatus(
            @PathVariable Long petId,
            @RequestParam AdoptionStatus adoptionStatus) {
        PetResponse response = petService.updateAdoptionStatus(petId, adoptionStatus);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{petId}/health-status")
    public ResponseEntity<PetResponse> updateHealthStatus(
            @PathVariable Long petId,
            @RequestParam HealthStatus healthStatus) {
        PetResponse response = petService.updateHealthStatus(petId, healthStatus);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{petId}/vaccination/vaccination-status")
    public ResponseEntity<PetResponse> updateVaccinationStatus(
            @PathVariable Long petId,
            @RequestParam VaccinationStatus vaccinationStatus) {
        PetResponse response = petService.updateVacciantionStatus(petId, vaccinationStatus);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{petId}/photo")
    public ResponseEntity<PetResponse> updatePetImage(
            @PathVariable Long petId,
            @RequestParam String photoUrl) {
        PetResponse response = petService.updatePetImage(petId, photoUrl);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/filter/health/{healthStatus}")
    public ResponseEntity<Page<PetResponse>> getByHealthStatus(
            @PathVariable HealthStatus healthStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(petService.getByHealthStatus(healthStatus, page, size));
    }

    @GetMapping("/filter/vaccination/{vaccinationStatus}")
    public ResponseEntity<Page<PetResponse>> getByVaccinationStatus(
            @PathVariable VaccinationStatus vaccinationStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(petService.getByVaccinationStatus(vaccinationStatus, page, size));
    }

    @GetMapping("/filter/adoption/{status}")
    public ResponseEntity<Page<PetResponse>> getByAdoptionStatus(
            @PathVariable("status") AdoptionStatus adoptionStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(petService.getByAdoptionStatus(adoptionStatus, page, size));
    }

    @GetMapping
    public ResponseEntity<Page<PetResponse>> getAllPets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(petService.getAll(page, size));
    }
}
