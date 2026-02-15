package com.petadoption.contracts.dtos.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class DailyObservationRequest {
    private Long observationId;
    private Long petId;
    private LocalDate observationDate;
    private String notes;
}
