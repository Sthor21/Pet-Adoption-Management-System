package com.petadoption.medical.repository;
import com.petadoption.medical.entity.VaccinationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VaccinationRecordRepository extends JpaRepository<VaccinationRecord, Long> {

    List<VaccinationRecord> findByPetId(Long petId);


    // Find vaccinations due within next N days
    @Query("SELECT v FROM VaccinationRecord v WHERE v.nextDueDate BETWEEN :startDate AND :endDate")
    List<VaccinationRecord> findVaccinationsDueBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Find the most recent vaccination for a pet
    Optional<VaccinationRecord> findTopByPetIdOrderByVaccinationDateDesc(Long petId);

    //find vaccinations overdue and due within next N days
    @Query("SELECT v FROM VaccinationRecord v WHERE v.nextDueDate < :currentDate OR v.nextDueDate BETWEEN :startDate AND :endDate")
    List<VaccinationRecord> findOverdueAndDueVaccinations(
            @Param("currentDate") LocalDate currentDate,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Find overdue vaccinations
    @Query("SELECT v FROM VaccinationRecord v WHERE v.nextDueDate < :currentDate")
    List<VaccinationRecord> findOverdueVaccinations(@Param("currentDate") LocalDate currentDate);
}
