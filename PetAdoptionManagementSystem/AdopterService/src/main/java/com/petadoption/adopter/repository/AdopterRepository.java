package com.petadoption.adopter.repository;

import com.petadoption.adopter.entity.Adopter;
import com.petadoption.contracts.enums.AdopterStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AdopterRepository extends JpaRepository<Adopter, Long> {

    Optional<Adopter> findByAdopterId(Long adopterId);

    Optional<Adopter> findByEmail(String email);

    Optional<Adopter> findByUserId(Long userId);

    Page<Adopter> findByStatus(AdopterStatus status, Pageable pageable);

    Page<Adopter> findByRegisteredByVolunteerId(Long volunteerId, Pageable pageable);

    boolean existsByEmail(String email);

    // Find adopters registered within date range
    @Query("SELECT a FROM Adopter a WHERE a.registrationDate BETWEEN :startDate AND :endDate")
    Page<Adopter> findByRegistrationDateBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // Find active adopters with specific preference
    Page<Adopter> findByStatusAndPreferredPetType(AdopterStatus status, String petType, Pageable pageable);

    // Count adopters by status
    long countByStatus(AdopterStatus status);

    // Search adopters by name (case-insensitive, partial match)
    @Query("SELECT a FROM Adopter a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Adopter> searchByName(@Param("name") String name);
}
