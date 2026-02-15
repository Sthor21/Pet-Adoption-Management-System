package com.petadoption.medical.client;

import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.request.VaccinationRecordRequest;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "validation-service", path = "/validation-service")
public interface ValidationClient {
    @PostMapping("/medical")
    public ValidationResponse validateMedical(@RequestBody VaccinationRecordRequest request);

    @GetMapping("/health/{petId}")
    public ValidationResponse validateHealthClearance(@PathVariable Long petId);
}
