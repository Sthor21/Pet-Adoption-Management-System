package com.petadoption.contracts.dtos.response;

import com.petadoption.contracts.enums.AdopterStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdopterResponse {

    private Long adopterId;
    private Long userId;

    // Basic Info
    private String name;
    private String email;
    private String phone;
    private String address;

    // Preferences
    private String preferredPetType;

    // Registration Info
    private Long registeredByVolunteerId;
    private String volunteerName;  // Enriched from Volunteer Service (future)
    private LocalDate registrationDate;

    // Status
    private AdopterStatus status;

    private String notes;

    // Adoption History (enriched from Adoption Service)
    private AdoptionHistorySummary adoptionHistory;
}
