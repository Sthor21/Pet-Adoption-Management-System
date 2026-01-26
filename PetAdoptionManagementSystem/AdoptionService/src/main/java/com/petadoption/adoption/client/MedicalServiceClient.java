package com.petadoption.adoption.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
@FeignClient(name = "MedicalService", url = "${medical.service.url:http://localhost:8082}")
public interface MedicalServiceClient {

    @GetMapping("/api/health-certificates/pet/{petId}/adoption-eligibility")
    boolean checkAdoptionEligibility(@PathVariable Long petId);

    @GetMapping(value = "/generate/{petId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public byte[] generateHealthCertificatePdf(
            @PathVariable Long petId,
            @RequestParam Long vetId);
}
