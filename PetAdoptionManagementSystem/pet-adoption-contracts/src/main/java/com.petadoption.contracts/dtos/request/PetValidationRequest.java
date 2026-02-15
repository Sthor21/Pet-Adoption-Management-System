package com.petadoption.contracts.dtos.request;

import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetValidationRequest {
    private String petName;
    private String petType;
    private String petBreed;
    private Integer ageInMonths;
    private AdoptionStatus adoptionStatus;
    private HealthStatus healthStatus;
    private VaccinationStatus vaccinationStatus;
    private String photoUrl;
}
