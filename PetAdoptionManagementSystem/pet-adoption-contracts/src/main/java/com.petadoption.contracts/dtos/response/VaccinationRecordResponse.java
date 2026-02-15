package com.petadoption.contracts.dtos.response;

import com.petadoption.contracts.enums.VaccinationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VaccinationRecordResponse {
    private Long id;
    private Long petId;
    private LocalDate vaccinationDate;
    private LocalDate nextDueDate;
    private String administeredBy;  // Vet name (joined)
    private String vaccineDetails;
    private VaccinationStatus status;  // Calculated dynamically
}
