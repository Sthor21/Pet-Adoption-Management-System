package com.petadoption.medical.client;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "petService", url = "${pet.service.url:http://localhost:8081}/pet-service")
public interface PetServiceClient {

    @PatchMapping("/{petId}/health-status")
    public ResponseEntity<Void> updateHealthStatus(
            @PathVariable Long petId,
            @RequestParam HealthStatus healthStatus);

    @PatchMapping("/{petId}/vaccination/vaccination-status")
    public ResponseEntity<Void> updateVaccinationStatus(
            @PathVariable Long petId,
            @RequestParam VaccinationStatus vaccinationStatus);

    @GetMapping("/{petId}")
    public ResponseEntity<PetResponse> getPetById(@PathVariable Long petId);

}