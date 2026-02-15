package com.petadoption.medical.controller;

import com.petadoption.contracts.dtos.response.HealthCertificateData;
import com.petadoption.medical.service.HealthCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/medical-service/health-certificates")
public class     HealthCertificateController {

    private final HealthCertificateService healthCertificateService;

    @Autowired
    public HealthCertificateController(HealthCertificateService healthCertificateService) {
        this.healthCertificateService = healthCertificateService;
    }

    /**
     * Endpoint to generate and download the Health Certificate PDF for a pet.
     *
     * GET /medical-servicehealth-certificates/generate/{petId}?vetId={vetId}
     *
     * Returns the PDF as an attachment with a meaningful filename based on the certificate number.
     */
    @GetMapping(value = "/generate/{petId}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<ByteArrayResource> generateHealthCertificatePdf(
            @PathVariable Long petId,
            @RequestParam Long vetId) throws IOException {

        // Prepare the data (this also performs validations like vet existence)
        HealthCertificateData data = healthCertificateService.prepareHealthCertificateData(petId, vetId);

        // Generate the PDF bytes
        byte[] pdfBytes = healthCertificateService.generateHealthCertificatePDF(data);

        // Build filename
        String filename = "Health_Certificate_" + data.getCertificateNumber() + ".pdf";

        // Prepare headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename)
                .build());
        headers.setContentLength(pdfBytes.length);

        // Wrap bytes in ByteArrayResource (more efficient for streaming)
        ByteArrayResource resource = new ByteArrayResource(pdfBytes);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }

}