package com.petadoption.pet.repository;

import com.petadoption.pet.entity.Pet;
import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {

    // Find methods
    Optional<Pet> findByPetId(Long petId);

    @Override
    Page<Pet> findAll(Pageable pageable);
    Page<Pet> findByHealthStatus(HealthStatus healthStatus, Pageable pageable);
    Page<Pet> findByVaccinationStatus(VaccinationStatus vaccinationStatus, Pageable pageable);
    Page<Pet> findByAdoptionStatus(AdoptionStatus adoptionStatus, Pageable pageable);

    // Delete method
    void deleteByPetId(Long petId);
}