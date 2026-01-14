package com.petadoption.pet.dto.response;

import lombok.*;

import java.time.LocalDate;

@Data
public class DailyObservationResponse {
    private Long observationId;
    private Long petId;
    private LocalDate observationDate;
    private String notes;
}
