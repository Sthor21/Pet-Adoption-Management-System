package com.petadoption.medical.scheduler;

import com.petadoption.medical.client.PetServiceClient;
import com.petadoption.medical.entity.VaccinationRecord;
import com.petadoption.contracts.enums.VaccinationStatus;
import com.petadoption.medical.repository.VaccinationRecordRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
    public class VaccinationReminderScheduler {

        private final VaccinationRecordRepository vaccinationRepository;
        private final PetServiceClient petClient;
        private static final Logger logger = LoggerFactory.getLogger(VaccinationReminderScheduler.class);

        public VaccinationReminderScheduler(VaccinationRecordRepository vaccinationRepository, PetServiceClient petClient) {
            this.vaccinationRepository = vaccinationRepository;
            this.petClient = petClient;
        }

        // Runs every day at 1:00 AM
        @Scheduled(cron = "0 0 1 * * *")
        @Transactional // Good practice for DB batch ops
        public void updateVaccinationStatuses() {
            LocalDate today = LocalDate.now();
            LocalDate in30Days = today.plusDays(30);
            logger.info("--- Starting Daily Vaccination Status Update ---");
            List<VaccinationRecord> records = vaccinationRepository
                    .findOverdueAndDueVaccinations(today, today, in30Days);

            for (VaccinationRecord record : records) {
                if(record.getNextDueDate().isBefore(today) ||
                   record.getNextDueDate().isEqual(today)) {
                    // Overdue
                    updatePetStatusSafely(record.getPetId(), VaccinationStatus.OVERDUE);
                    //send notification in form of logs
                    logger.info("Vacciantion overddue for Pet ID: {} on {}", record.getPetId(), record.getNextDueDate());
                } else if (record.getNextDueDate().isAfter(today) &&
                           record.getNextDueDate().isBefore(in30Days.plusDays(1))) {

                    updatePetStatusSafely(record.getPetId(), VaccinationStatus.DUE_SOON);
                    //send notification in form of logs
                    logger.info("Vacciantion due for Pet ID: {} on {}", record.getPetId(), record.getNextDueDate());
                }
            }

            logger.info("--- Completed Daily Vaccination Status Update ---");
        }


        private void updatePetStatusSafely(Long petId, VaccinationStatus status) {
            try {
                // Call Pet Service via Feign
                petClient.updateVaccinationStatus(petId, status);
            } catch (Exception e) {
                logger.error("Failed to update status for Pet ID: {}. Error: {}", petId, e.getMessage());
            }
        }
    }