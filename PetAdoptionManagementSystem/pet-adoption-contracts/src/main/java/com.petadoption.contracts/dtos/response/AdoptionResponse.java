package com.petadoption.contracts.dtos.response;

import com.petadoption.contracts.enums.AdoptionRequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionResponse {

    private Long requestId;
    private Long petId;
    private String petName;  // Enriched from Pet Service
    private Long adopterId;
    private String adopterName;  // Enriched from Adopter Service (future)

    private LocalDate requestDate;
    private AdoptionRequestStatus status;

    private Long approvedBy;
    private LocalDate approvalDate;
    private String rejectionReason;

    private Long assistedByVolunteerId;
    private String volunteerName;  // Enriched from Volunteer Service (future)

    private String notes;
}
