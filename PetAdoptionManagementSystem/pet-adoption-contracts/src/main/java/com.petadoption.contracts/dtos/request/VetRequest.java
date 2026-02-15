package com.petadoption.contracts.dtos.request;

import com.petadoption.contracts.enums.VetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VetRequest {

    @NotBlank(message = "Name is required")
    private String name;
    @NotBlank(message = "specialization is required")
    private String specialization;
    @NotBlank(message = "phone is required")
    private String phone;
    @NotNull(message = "Status is required")
    private VetStatus status;
}

