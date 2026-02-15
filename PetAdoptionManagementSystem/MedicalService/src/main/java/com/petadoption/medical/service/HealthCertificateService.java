package com.petadoption.medical.service;
import com.petadoption.contracts.dtos.response.HealthCertificateData;
import java.io.IOException;

public interface HealthCertificateService {

    HealthCertificateData prepareHealthCertificateData(Long petId, Long vetId);

    byte[] generateHealthCertificatePDF(HealthCertificateData data) throws IOException;

    String generateCertificateNumber();

    boolean isPetFitForAdoption(Long petId);
}
