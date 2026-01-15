// java
package com.petadoption.medical.dto.response;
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
}