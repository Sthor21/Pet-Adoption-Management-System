// java
package com.petadoption.pet.dto.response;

import com.petadoption.pet.enums.AdoptionStatus;
import com.petadoption.pet.enums.HealthStatus;
import com.petadoption.pet.enums.VaccinationStatus;
import lombok.*;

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