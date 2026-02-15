package com.petadoption.contracts.dtos.response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DailyObservationResponse {
    private Long observationId;
    private Long petId;
    private LocalDate observationDate;
    private String notes;
}
