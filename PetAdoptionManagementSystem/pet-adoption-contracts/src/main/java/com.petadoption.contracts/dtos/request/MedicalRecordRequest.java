package com.petadoption.contracts.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordRequest {

    @NotNull(message = "Pet ID is required")
    private Long petId;

    @NotNull(message = "Vet ID is required")
    private Long vetId;

    @NotNull(message = "Visit date is required")
    private LocalDate visitDate;

    @NotBlank(message = "Chief complaint is required")
    private String chiefComplaint;

    private LocalDate expectedRecoveryDate;

    private String notes;
}