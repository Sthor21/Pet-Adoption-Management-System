package com.petadoption.adopter.client;

import com.petadoption.contracts.dtos.request.PetValidationRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "validation-service", path = "/validation-service")
public interface ValidationClient {
    @PostMapping("/adopter")
    public ValidationResponse validateAdopter(@RequestBody AdopterResponse request);

    @GetMapping("/adopter/{adopterId}")
    public ValidationResponse validateAdopterExists(@PathVariable Long adopterId);
}
