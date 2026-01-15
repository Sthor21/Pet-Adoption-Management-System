package com.petadoption.medical.dto.response;

import com.petadoption.medical.enums.VetStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VetResponse {
    private Long vetId;
    private String name;
    private String specialization;
    private String phone;
    private VetStatus status;
}

