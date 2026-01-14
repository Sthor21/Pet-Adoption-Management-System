package com.petadoption.pet.repository;

import com.petadoption.pet.entity.DailyObservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface DailyObservationRepository extends JpaRepository<DailyObservation, Long> {

    Optional<DailyObservation> findById(Long observationID);
    List<DailyObservation> findAllByPet_PetId(Long petId);
    List<DailyObservation> findAllByPet_PetIdAndObservationDateBetween(Long petId, LocalDate startDate, LocalDate endDate);
    long countByPet_PetId(Long petId);
}
