package com.petadoption.medical.entity;

import com.petadoption.contracts.enums.HealthStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="medical_records")
public class MedicalRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recordId;

    @NotNull(message = "Pet ID is required")
    @Column(nullable = false)
    private Long petId;

    @NotNull(message = "Treating Vet is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet treatedBy;

    @NotNull(message = "Visit date is required")
    @PastOrPresent(message = "Visit date cannot be in the future")
    @Column(nullable = false)
    private LocalDate visitDate;

    @NotBlank(message = "Chief complaint is required")
    @Column(length = 500, nullable = false)
    private String chiefComplaint; // e.g., "Limping on left leg"

    // Optional: Can be null if the pet hasn't recovered yet
    private LocalDate expectedRecoveryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HealthStatus healthStatus;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
