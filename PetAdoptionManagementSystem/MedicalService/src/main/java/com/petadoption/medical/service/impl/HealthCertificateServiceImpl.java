package com.petadoption.medical.service.impl;
import com.petadoption.medical.client.PetServiceClient;
import com.petadoption.contracts.dtos.response.HealthCertificateData;
import com.petadoption.contracts.dtos.response.MedicalRecordSummary;
import com.petadoption.contracts.dtos.response.PetResponse;
import com.petadoption.medical.entity.MedicalRecord;
import com.petadoption.medical.entity.VaccinationRecord;
import com.petadoption.medical.entity.Vet;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.medical.repository.MedicalRecordRepository;
import com.petadoption.medical.repository.VaccinationRecordRepository;
import com.petadoption.medical.repository.VetRepository;
import com.petadoption.medical.service.HealthCertificateService;
import com.petadoption.medical.service.VaccinationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class HealthCertificateServiceImpl implements HealthCertificateService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final VaccinationRecordRepository vaccinationRecordRepository;
    private final VetRepository VetRepository;
    private final VaccinationRecordService vaccinationRecordService;
    private final PetServiceClient  petServiceClient;

    @Autowired
    private TemplateEngine templateEngine;

    public HealthCertificateServiceImpl(MedicalRecordRepository medicalRecordRepository, VaccinationRecordRepository vaccinationRecordRepository, VetRepository vetRepository, VaccinationRecordService vaccinationRecordServiceService, VaccinationRecordService vaccinationRecordService, PetServiceClient petServiceClient) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.vaccinationRecordRepository = vaccinationRecordRepository;
        VetRepository = vetRepository;
        this.vaccinationRecordService = vaccinationRecordService;
        this.petServiceClient = petServiceClient;
    }

    @Override
    public HealthCertificateData prepareHealthCertificateData(Long petId, Long vetId) {
        HealthCertificateData data = new HealthCertificateData();

        // Fetch pet details from Pet Service
        PetResponse pet = petServiceClient.getPetById(petId).getBody();
        data.setPetName(pet.getPetName());
        data.setPetType(pet.getPetType());
        data.setPetBreed(pet.getPetBreed());
        data.setAgeInMonths(pet.getAgeInMonths());

        // Get vaccination info
        VaccinationRecord latestVaccination = vaccinationRecordRepository
                .findTopByPetIdOrderByVaccinationDateDesc(petId)
                .orElse(null);

        if (latestVaccination != null) {
            data.setLastVaccinationDate(latestVaccination.getVaccinationDate());
            data.setNextVaccinationDue(latestVaccination.getNextDueDate());
        }

        VaccinationStatus vacStatus = vaccinationRecordService.calculateVaccinationStatus(petId);
        data.setVaccinationStatus(vacStatus.toString());

        // Get medical records from last 6 months
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);
        List<MedicalRecord> recentRecords = medicalRecordRepository
                .findByPetIdAndVisitDateBetween(petId, sixMonthsAgo, LocalDate.now());

        List<MedicalRecordSummary> summaries = recentRecords.stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
        data.setRecentMedicalRecords(summaries);

        // Certificate metadata
        data.setIssuedDate(LocalDate.now());
        data.setCertificateNumber(generateCertificateNumber());

        Vet vet = VetRepository.findById(vetId)
                .orElseThrow(() -> new IllegalArgumentException("Vet not found"));
        data.setIssuedByVetName(vet.getName());

        // Overall health assessment
        boolean fitForAdoption = isPetFitForAdoption(petId);
        data.setOverallHealthStatus(fitForAdoption ? "FIT FOR ADOPTION" : "NOT FIT FOR ADOPTION");

        return data;
    }

    @Override
    public byte[] generateHealthCertificatePDF(HealthCertificateData data) throws IOException {
        Context context = new Context();
        context.setVariable("petName", data.getPetName());
        context.setVariable("petType", data.getPetType());
        context.setVariable("petBreed", data.getPetBreed());
        context.setVariable("ageInMonths", data.getAgeInMonths());
        context.setVariable("lastVaccinationDate", data.getLastVaccinationDate());
        context.setVariable("nextVaccinationDue", data.getNextVaccinationDue());
        context.setVariable("vaccinationStatus", data.getVaccinationStatus());
        context.setVariable("recentMedicalRecords", data.getRecentMedicalRecords());
        context.setVariable("issuedDate", data.getIssuedDate());
        context.setVariable("issuedByVetName", data.getIssuedByVetName());
        context.setVariable("certificateNumber", data.getCertificateNumber());
        context.setVariable("overallHealthStatus", data.getOverallHealthStatus());

        String htmlContent = templateEngine.process("health-certificate", context);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        ITextRenderer renderer = new ITextRenderer();
        renderer.setDocumentFromString(htmlContent);
        renderer.layout();
        renderer.createPDF(outputStream);

        return outputStream.toByteArray();
    }

    @Override
    public String generateCertificateNumber() {
        return "CERT-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public boolean isPetFitForAdoption(Long petId) {
        // Check vaccination status
        VaccinationStatus vacStatus = vaccinationRecordService.calculateVaccinationStatus(petId);
        if (vacStatus == VaccinationStatus.OVERDUE || vacStatus == VaccinationStatus.NEVER_VACCINATED) {
            return false;
        }

        // Check latest medical record
        MedicalRecord latestRecord = medicalRecordRepository
                .findTopByPetIdOrderByVisitDateDesc(petId);

        if (latestRecord == null) {
            return true; // No medical issues
        }

        HealthStatus healthStatus = latestRecord.getHealthStatus();
        return healthStatus == HealthStatus.HEALTHY || healthStatus == HealthStatus.RECOVERED;
    }

    private MedicalRecordSummary toSummary(MedicalRecord record) {
        MedicalRecordSummary summary = new MedicalRecordSummary();
        summary.setVisitDate(record.getVisitDate());
        summary.setChiefComplaint(record.getChiefComplaint());
        summary.setHealthStatus(record.getHealthStatus().toString());
        summary.setNotes(record.getNotes());
        return summary;
    }
}
