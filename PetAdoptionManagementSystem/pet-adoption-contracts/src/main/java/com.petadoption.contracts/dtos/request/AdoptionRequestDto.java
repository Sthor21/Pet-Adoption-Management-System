package com.petadoption.contracts.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionRequestDto {
    private Long petId;
    private Long adopterId;
    private Long assistedByVolunteerId;  // Optional
    private String notes;
}