package com.petadoption.pet.service;

import com.petadoption.contracts.dtos.request.PetRequest;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

public interface PetService {
    PetResponse createPet(PetRequest petRequest);
    PetResponse updatePet(Long petId,PetRequest petRequest);
    PetResponse getPetById(Long petId);
    void deletePet(Long petId);
    PetResponse updateAdoptionStatus(Long petId, AdoptionStatus adoptionStatus);
    PetResponse updateHealthStatus(Long petId, HealthStatus healthStatus);
    PetResponse updateVacciantionStatus(Long petId, VaccinationStatus vaccinationStatus);
    PetResponse updatePetImage(Long petId, String photoUrl);
    Page<PetResponse> getAll(int page, int size);
    Page<PetResponse> getByHealthStatus(HealthStatus healthStatus,int page, int size);
    Page<PetResponse> getByAdoptionStatus(AdoptionStatus adoptionStatus,int page, int size);
    Page<PetResponse> getByVaccinationStatus(VaccinationStatus vaccinationStatus, int page, int size);

}
