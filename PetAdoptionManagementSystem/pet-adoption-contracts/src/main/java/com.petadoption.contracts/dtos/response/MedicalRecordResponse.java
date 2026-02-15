package com.petadoption.contracts.dtos.response;

import com.petadoption.contracts.enums.HealthStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordResponse {
    private Long recordId;
    private Long petId;
    private Long vetId;
    private String vetName;  // Vet name (joined)
    private LocalDate visitDate;
    private String chiefComplaint;
    private LocalDate expectedRecoveryDate;
    private HealthStatus healthStatus;
    private String notes;
}
