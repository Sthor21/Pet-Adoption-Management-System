package com.petadoption.pet.service;

import com.petadoption.pet.dto.request.PetRequest;
import com.petadoption.pet.dto.response.PetResponse;
import com.petadoption.pet.enums.AdoptionStatus;
import com.petadoption.pet.enums.HealthStatus;
import com.petadoption.pet.enums.VaccinationStatus;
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
