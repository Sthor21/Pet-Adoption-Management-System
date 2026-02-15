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
public class PetRequest {

    @NotBlank(message = "Pet name is required")
    @Size(min = 1, max = 100)
    private String petName;

    @NotBlank(message = "Type is required")
    @Size(min = 1, max = 50)
    private String petType;

    @NotBlank(message = "Breed is required")
    @Size(min = 1, max = 100)
    private String petBreed;

    @NotNull(message = "Age is required")
    private Integer ageInMonths;

    @NotBlank(message = "Adoption Status is required")
    private AdoptionStatus adoptionStatus;

    @NotBlank(message = "Health Status is required")
    private HealthStatus healthStatus;

    @NotBlank(message = "Vaccination Status is required")
    private VaccinationStatus vaccinationStatus;

    private String photoUrl;
}