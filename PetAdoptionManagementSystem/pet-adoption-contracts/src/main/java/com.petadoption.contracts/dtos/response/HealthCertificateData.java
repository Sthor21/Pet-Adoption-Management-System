package com.petadoption.contracts.dtos.response;

import com.petadoption.contracts.dtos.response.MedicalRecordSummary;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HealthCertificateData {
    // Pet info
    private String petName;
    private String petType;
    private String petBreed;
    private Integer ageInMonths;

    // Vaccination info
    private LocalDate lastVaccinationDate;
    private LocalDate nextVaccinationDue;
    private String vaccinationStatus;

    // Medical records (last 6 months)
    private List<MedicalRecordSummary> recentMedicalRecords;

    // Certificate metadata
    private LocalDate issuedDate;
    private String issuedByVetName;
    private String certificateNumber;
    private String overallHealthStatus;
}