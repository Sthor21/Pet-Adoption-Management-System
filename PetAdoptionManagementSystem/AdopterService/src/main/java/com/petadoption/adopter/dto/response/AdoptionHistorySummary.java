package com.petadoption.adopter.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionHistorySummary {

    private Long totalRequests;
    private Long pendingRequests;
    private Long approvedAdoptions;
    private Long rejectedRequests;
}