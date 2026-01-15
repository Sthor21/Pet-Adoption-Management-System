package com.petadoption.medical.dto.request;

import com.petadoption.medical.entity.Vet;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VaccinationRecordRequest {

    @NotNull(message = "Pet ID is required")
    private Long petId;

    @NotNull(message = "Vaccination date is required")
    private LocalDate vaccinationDate;

    @NotNull(message = "Administered by (vet ID) is required")
    private Long administeredBy;

    private String vaccineDetails;
}