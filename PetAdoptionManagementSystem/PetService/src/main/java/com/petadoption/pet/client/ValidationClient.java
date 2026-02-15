package com.petadoption.pet.client;

import com.petadoption.contracts.dtos.request.PetValidationRequest;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "validation-service", path = "/validation-service")
public interface ValidationClient {
    @PostMapping("/pet")
    public ValidationResponse validatePet(@RequestBody PetValidationRequest request);

}
