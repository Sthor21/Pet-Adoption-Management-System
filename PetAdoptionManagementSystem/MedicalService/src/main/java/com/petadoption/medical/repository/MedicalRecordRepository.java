package com.petadoption.medical.repository;

import com.petadoption.medical.entity.MedicalRecord;
import com.petadoption.contracts.enums.HealthStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    Optional<MedicalRecord> findByRecordId(Long recordId);

    List<MedicalRecord> findByPetId(Long petId);

    // Find medical records within date range
    @Query("SELECT m FROM MedicalRecord m WHERE m.petId = :petId AND m.visitDate BETWEEN :startDate AND :endDate ORDER BY m.visitDate DESC")
    List<MedicalRecord> findByPetIdAndVisitDateBetween(
            @Param("petId") Long petId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    MedicalRecord findTopByPetIdOrderByVisitDateDesc(Long petId);
    // Find records with expired treatment (for scheduler)
    @Query("SELECT m FROM MedicalRecord m WHERE m.healthStatus = :status AND m.expectedRecoveryDate < :currentDate")
    List<MedicalRecord> findByHealthStatusAndExpectedRecoveryDateBefore(
            @Param("status") HealthStatus status,
            @Param("currentDate") LocalDate currentDate
    );

    // Count medical records for a pet (to detect chronic conditions)
    @Query("SELECT COUNT(m) FROM MedicalRecord m WHERE m.petId = :petId AND m.visitDate > :sinceDate")
    long countRecentVisits(@Param("petId") Long petId, @Param("sinceDate") LocalDate sinceDate);
}
