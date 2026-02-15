package com.petadoption.adoption.repository;

import com.petadoption.adoption.entity.AdoptionRequest;
import com.petadoption.contracts.enums.AdoptionRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdoptionRequestRepository extends JpaRepository<AdoptionRequest, Long> {

    Optional<AdoptionRequest> findByRequestId(Long requestId);

    List<AdoptionRequest> findByAdopterId(Long adopterId);

    List<AdoptionRequest> findByPetId(Long petId);

    List<AdoptionRequest> findByStatus(AdoptionRequestStatus status);

    // Check if adopter already has a pending request for this pet
    @Query("SELECT a FROM AdoptionRequest a WHERE a.adopterId = :adopterId AND a.petId = :petId AND a.status = :status")
    Optional<AdoptionRequest> findByAdopterIdAndPetIdAndStatus(
            @Param("adopterId") Long adopterId,
            @Param("petId") Long petId,
            @Param("status") AdoptionRequestStatus status
    );

    // Find all pending requests for a specific pet
    List<AdoptionRequest> findByPetIdAndStatus(Long petId, AdoptionRequestStatus status);

    // Find requests by volunteer
    List<AdoptionRequest> findByAssistedByVolunteerId(Long volunteerId);

    // Find requests approved by specific admin
    List<AdoptionRequest> findByApprovedBy(Long approvedBy);

    // Find requests within date range
    @Query("SELECT a FROM AdoptionRequest a WHERE a.requestDate BETWEEN :startDate AND :endDate")
    List<AdoptionRequest> findByRequestDateBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Count adoptions by status
    long countByStatus(AdoptionRequestStatus status);

    // Count successful adoptions for an adopter
    long countByAdopterIdAndStatus(Long adopterId, AdoptionRequestStatus status);
}
