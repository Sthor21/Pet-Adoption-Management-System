package com.petadoption.contracts.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdopterUpdateRequest {

    private String name;
    private String phone;
    private String address;
    private String preferredPetType;
    private String notes;
}