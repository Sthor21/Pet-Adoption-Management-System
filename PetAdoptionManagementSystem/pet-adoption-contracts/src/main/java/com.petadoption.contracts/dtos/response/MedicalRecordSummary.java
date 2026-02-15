package com.petadoption.contracts.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MedicalRecordSummary {
    private LocalDate visitDate;
    private String chiefComplaint;
    private String healthStatus;
    private String notes;
}
