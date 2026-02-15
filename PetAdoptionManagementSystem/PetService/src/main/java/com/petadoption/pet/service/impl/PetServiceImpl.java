package com.petadoption.pet.service.impl;

import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.pet.Mappers.PetMapper;
import com.petadoption.contracts.dtos.request.PetRequest;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.pet.client.ValidationClient;
import com.petadoption.pet.entity.Pet;
import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.pet.repository.PetRepository;
import com.petadoption.pet.service.PetService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class PetServiceImpl implements PetService {
    private final PetRepository petRepository;
    private final PetMapper petMapper;
    private final ValidationClient validationClient;
    public PetServiceImpl(PetRepository petRepository, PetMapper petMapper, ValidationClient validationClient) {
        this.petRepository = petRepository;
        this.petMapper = petMapper;
        this.validationClient = validationClient;
    }

    @Override
    public PetResponse createPet(PetRequest petRequest) {
        ValidationResponse response = validationClient.validatePet(petMapper.toPetValidationRequest(petRequest));
        if(!response.isValid()){
            throw new IllegalArgumentException("Invalid pet data: " + String.join(", ", response.getErrors()));
        }
        Pet pet=petMapper.toPetEntity(petRequest);
        if(pet==null){
            throw new IllegalArgumentException("Invalid pet data");
        }
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);

    }

    @Override
    public PetResponse updatePet(Long petId, PetRequest petRequest) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        pet.setPetName(petRequest.getPetName());
        pet.setPetType(petRequest.getPetType());
        pet.setPetBreed(petRequest.getPetBreed());
        pet.setAgeInMonths(petRequest.getAgeInMonths());
        pet.setAdoptionStatus(petRequest.getAdoptionStatus());
        pet.setHealthStatus(petRequest.getHealthStatus());
        pet.setVaccinationStatus(petRequest.getVaccinationStatus());
        pet.setPhotoUrl(petRequest.getPhotoUrl());
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);
    }

    @Override
    public PetResponse getPetById(Long petId) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        return petMapper.toPetResponse(pet);
    }

    @Override
    @Transactional
    public void deletePet(Long petId) {
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        petRepository.deleteByPetId(petId);

    }

    @Override
    public PetResponse updateAdoptionStatus(Long petId,  AdoptionStatus adoptionStatus) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        pet.setAdoptionStatus(adoptionStatus);
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);
    }

    @Override
    public PetResponse updateHealthStatus(Long petId, HealthStatus healthStatus) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        pet.setHealthStatus(healthStatus);
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);
    }

    @Override
    public PetResponse updateVacciantionStatus(Long petId, VaccinationStatus vaccinationStatus) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        pet.setVaccinationStatus(vaccinationStatus);
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);
    }

    @Override
    public PetResponse updatePetImage(Long petId, String photoUrl) {
        Pet pet=petRepository.findByPetId(petId).get();
        if(petRepository.findByPetId(petId).isEmpty()){
            throw new IllegalArgumentException("Pet not found");
        }
        pet.setPhotoUrl(photoUrl);
        petRepository.save(pet);
        return petMapper.toPetResponse(pet);
    }

    @Override
    public Page<PetResponse> getAll(int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<Pet> petPage = petRepository.findAll(pageable);
        return petPage.map(petMapper::toPetResponse);
    }

    @Override
    public Page<PetResponse> getByHealthStatus(HealthStatus healthStatus, int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<Pet> petPage = petRepository.findByHealthStatus(healthStatus,pageable);
        return petPage.map(petMapper::toPetResponse);
    }

    @Override
    public Page<PetResponse> getByAdoptionStatus(AdoptionStatus adoptionStatus, int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<Pet> petPage = petRepository.findByAdoptionStatus(adoptionStatus,pageable);
        return petPage.map(petMapper::toPetResponse);
    }

    @Override
    public Page<PetResponse> getByVaccinationStatus(VaccinationStatus vaccinationStatus, int page, int size) {
        Pageable pageable = Pageable.ofSize(size).withPage(page);
        Page<Pet> petPage = petRepository.findByVaccinationStatus(vaccinationStatus,pageable);
        return petPage.map(petMapper::toPetResponse);
    }
}
