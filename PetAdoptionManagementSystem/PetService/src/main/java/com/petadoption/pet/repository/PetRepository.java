package com.petadoption.pet.repository;

import com.petadoption.pet.entity.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    // Find methods
    Optional<Pet> findByPetId(Long petId);
    Optional<Pet> findByPetNameIgnoreCase(String petName);
    Page<Pet> findByPetTypeIgnoreCase(String petType, Pageable pageable);
    Page<Pet> findByPetBreedIgnoreCase(String petBreed, Pageable pageable);

    @Override
    Page<Pet> findAll(Pageable pageable);

    Page<Pet> findByAgeInMonthsBetween(Integer minAge, Integer maxAge, Pageable pageable);
    Page<Pet> findByHealthStatus(String healthStatus, Pageable pageable);
    Page<Pet> findByVaccinationStatus(String vaccinationStatus, Pageable pageable);
    Page<Pet> findByAdoptionStatus(String adoptionStatus, Pageable pageable);

    // Delete method
    void deleteByPetId(Long petId);
}