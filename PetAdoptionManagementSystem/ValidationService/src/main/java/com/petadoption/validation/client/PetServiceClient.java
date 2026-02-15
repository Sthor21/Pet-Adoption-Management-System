package com.petadoption.validation.client;

import com.petadoption.contracts.dtos.response.PetResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pet-service", path = "/pet-service")
public interface PetServiceClient {

    @GetMapping("/{petId}")
    PetResponse getPetById(@PathVariable("petId") Long petId);
}