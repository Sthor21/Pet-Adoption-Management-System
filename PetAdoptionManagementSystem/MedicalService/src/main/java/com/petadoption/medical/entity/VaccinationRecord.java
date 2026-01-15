package com.petadoption.medical.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "vaccination_records")
@NoArgsConstructor
@AllArgsConstructor
public class VaccinationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vaccinationRecordId;

    @NotNull(message = "Pet ID is required")
    @Column(nullable = false)
    private Long petId;

    @NotNull(message = "Vaccination date is required")
    @PastOrPresent(message = "Vaccination date cannot be in the future")
    @Column(nullable = false)
    private LocalDate vaccinationDate;

    // This is calculated by the service, but shouldn't be null in the DB
    @Column(nullable = false)
    private LocalDate nextDueDate;

    @NotNull(message = "Administering Vet ID is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet administeredBy;

    @NotBlank(message = "Vaccine details cannot be blank")
    @Column(nullable = false)
    private String vaccineDetails;
}
