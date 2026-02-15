package com.petadoption.adoption.client;

import com.petadoption.contracts.enums.PetAdoptionStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "petService", url = "${pet.service.url:http://localhost:8081}")
public interface PetServiceClient {
    @GetMapping("/{petId}")
    public ResponseEntity<?> getPetById(@PathVariable Long petId);

    @PatchMapping("/{petId}/adoption-status")
    public ResponseEntity<?> updateAdoptionStatus(
            @PathVariable Long petId,
            @RequestParam PetAdoptionStatus  adoptionStatus);
}