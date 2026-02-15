package com.petadoption.validation.client;

import com.petadoption.contracts.dtos.response.VaccinationRecordResponse;
import com.petadoption.contracts.enums.VaccinationStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "medical-service", path = "/api/vaccination-records")
public interface MedicalServiceClient {

    @GetMapping("/pet/{petId}")
    List<VaccinationRecordResponse> getVaccinationsByPetId(@PathVariable("petId") Long petId);

    @GetMapping("/pet/{petId}/status")
    VaccinationStatus getVaccinationStatus(@PathVariable("petId") Long petId);

    @GetMapping("/overdue")
    List<VaccinationRecordResponse> getOverdueVaccinations();
}
