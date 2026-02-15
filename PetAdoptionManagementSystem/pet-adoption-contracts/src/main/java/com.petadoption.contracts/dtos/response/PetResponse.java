// java
package com.petadoption.contracts.dtos.response;
import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetResponse {
    private Long petId;
    private String petName;
    private String petType;
    private String petBreed;
    private Integer ageInMonths;
    private AdoptionStatus adoptionStatus;
    private HealthStatus healthStatus;
    private VaccinationStatus vaccinationStatus;
    private String photoUrl;
}