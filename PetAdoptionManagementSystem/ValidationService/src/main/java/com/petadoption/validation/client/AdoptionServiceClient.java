package com.petadoption.validation.client;

import com.petadoption.contracts.dtos.response.AdoptionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "adoption-service", path = "/adoption-service")
public interface AdoptionServiceClient {

    @GetMapping("/adopter/{adopterId}")
    List<AdoptionResponse> getRequestsByAdopter(@PathVariable("adopterId") Long adopterId);

    @GetMapping("/pet/{petId}")
    List<AdoptionResponse> getRequestsByPet(@PathVariable("petId") Long petId);

    @GetMapping("/pet/{petId}/eligibility")
    Boolean checkPetEligibility(@PathVariable("petId") Long petId);
}