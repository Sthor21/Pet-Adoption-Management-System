package com.petadoption.pet.Mappers;

import com.petadoption.pet.dto.request.PetRequest;
import com.petadoption.pet.dto.response.PetResponse;
import com.petadoption.pet.entity.Pet;
import org.springframework.stereotype.Component;

@Component
public class PetMapper {

    public PetResponse toPetResponse(final Pet pet) {
        PetResponse petResponse = new PetResponse();
        petResponse.setPetId(pet.getPetId());
        petResponse.setPetName(pet.getPetName());
        petResponse.setPetType(pet.getPetType());
        petResponse.setPetBreed(pet.getPetBreed());
        petResponse.setAgeInMonths(pet.getAgeInMonths());
        petResponse.setAdoptionStatus(pet.getAdoptionStatus());
        petResponse.setHealthStatus(pet.getHealthStatus());
        petResponse.setVaccinationStatus(pet.getVaccinationStatus());
        petResponse.setPhotoUrl(pet.getPhotoUrl());
        return petResponse;
    }

    public Pet toPetEntity(final PetRequest petRequest) {
        Pet pet = new Pet();
        pet.setPetName(petRequest.getPetName());
        pet.setPetType(petRequest.getPetType());
        pet.setPetBreed(petRequest.getPetBreed());
        pet.setAgeInMonths(petRequest.getAgeInMonths());
        pet.setAdoptionStatus(petRequest.getAdoptionStatus());
        pet.setHealthStatus(petRequest.getHealthStatus());
        pet.setVaccinationStatus(petRequest.getVaccinationStatus());
        pet.setPhotoUrl(petRequest.getPhotoUrl());
        return pet;
    }
}


