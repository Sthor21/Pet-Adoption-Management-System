package com.petadoption.adopter.Services.impl;

import com.petadoption.adopter.Services.AdopterService;
import com.petadoption.adopter.client.AdoptionServiceClient;
import com.petadoption.adopter.client.ValidationClient;
import com.petadoption.contracts.dtos.request.AdopterRegistrationRequest;
import com.petadoption.contracts.dtos.request.AdopterUpdateRequest;
import com.petadoption.contracts.dtos.request.PreferenceUpdateRequest;
import com.petadoption.contracts.dtos.response.AdopterResponse;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.adopter.entity.Adopter;
import com.petadoption.contracts.enums.AdopterStatus;
import com.petadoption.contracts.enums.AdoptionRequestStatus;
import com.petadoption.adopter.mapper.AdopterMapper;
import com.petadoption.adopter.repository.AdopterRepository;
import com.petadoption.adopter.client.ValidationClient;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class AdopterServiceImpl implements AdopterService {
    private final AdopterRepository adopterRepository;
    private final AdopterMapper adopterMapper;
    private final AdoptionServiceClient adoptionServiceClient;
    private final ValidationClient validationClient;

    public AdopterServiceImpl(
            AdopterRepository adopterRepository,
            AdopterMapper adopterMapper,
            AdoptionServiceClient adoptionServiceClient,
            ValidationClient validationClient) {
        this.adopterRepository = adopterRepository;
        this.adopterMapper = adopterMapper;
        this.adoptionServiceClient = adoptionServiceClient;
        this.validationClient = validationClient;
    }

    @Override
    @Transactional
    public AdopterResponse registerAdopter(AdopterRegistrationRequest request) {
        log.info("Registering new adopter with email: {}", request.getEmail());

        // Map request to entity
        Adopter adopter = adopterMapper.toEntity(request);

        // Map to response for validation
        AdopterResponse tempResponse = adopterMapper.toResponse(adopter);

        // Validate adopter data
        ValidationResponse validation = validationClient.validateAdopter(tempResponse);
        if (!validation.isValid()) {
            log.error("Adopter validation failed: {}", validation.getErrors());
            throw new IllegalArgumentException("Invalid adopter data: " + validation.getErrors());
        }

        // Save adopter
        adopter = adopterRepository.save(adopter);
        log.info("Adopter registered successfully with ID: {}", adopter.getAdopterId());

        return adopterMapper.toResponse(adopter);
    }

    @Override
    public AdopterResponse getAdopterById(Long adopterId) {
        log.info("Fetching adopter by ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Adopter not found with ID: {}", adopterId);
            throw new RuntimeException(String.join("-", validation.getErrors()));
        }

        Optional<Adopter> optionalAdopter = adopterRepository.findByAdopterId(adopterId);
        if(optionalAdopter.isEmpty()) {
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public AdopterResponse getAdopterByEmail(String email) {
        log.info("Fetching adopter by email: {}", email);

        Optional<Adopter> optionalAdopter = adopterRepository.findByEmail(email);
        if(optionalAdopter.isEmpty()) {
            log.error("Adopter not found with email: {}", email);
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public AdopterResponse getAdopterByUserId(Long userId) {
        log.info("Fetching adopter by user ID: {}", userId);

        Optional<Adopter> optionalAdopter = adopterRepository.findByUserId(userId);
        if(optionalAdopter.isEmpty()) {
            log.error("Adopter not found with user ID: {}", userId);
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public Page<AdopterResponse> getAllAdopters(int page, int size) {
        log.info("Fetching all adopters - page: {}, size: {}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findAll(pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByStatus(AdopterStatus status, int page, int size) {
        log.info("Fetching adopters by status: {} - page: {}, size: {}", status, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByStatus(status, pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByVolunteer(Long volunteerId, int page, int size) {
        log.info("Fetching adopters by volunteer ID: {} - page: {}, size: {}", volunteerId, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByRegisteredByVolunteerId(volunteerId, pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByDateRange(LocalDate startDate, LocalDate endDate, int page, int size) {
        log.info("Fetching adopters by date range: {} to {} - page: {}, size: {}", startDate, endDate, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByRegistrationDateBetween(startDate, endDate, pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public List<AdopterResponse> searchAdoptersByName(String name) {
        log.info("Searching adopters by name: {}", name);

        return adopterRepository.searchByName(name).stream()
                .map(adopterMapper::toResponse)
                .toList();
    }

    @Override
    public Page<AdopterResponse> getAdoptersByPreference(String petType, int page, int size) {
        log.info("Fetching adopters by preference: {} - page: {}, size: {}", petType, page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByStatusAndPreferredPetType(AdopterStatus.ACTIVE, petType, pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    @Transactional
    public AdopterResponse updateAdopter(Long adopterId, AdopterUpdateRequest request) {
        log.info("Updating adopter with ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Cannot update - adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        // Update fields (email is NOT updatable)
        if (request.getName() != null) {
            adopter.setName(request.getName());
        }
        if (request.getPhone() != null) {
            adopter.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            adopter.setAddress(request.getAddress());
        }
        if (request.getPreferredPetType() != null) {
            adopter.setPreferredPetType(request.getPreferredPetType());
        }
        if (request.getNotes() != null) {
            adopter.setNotes(request.getNotes());
        }

        // Validate updated adopter data
        AdopterResponse tempResponse = adopterMapper.toResponse(adopter);
        ValidationResponse updateValidation = validationClient.validateAdopter(tempResponse);
        if (!updateValidation.isValid()) {
            log.error("Updated adopter data validation failed: {}", updateValidation.getErrors());
            throw new IllegalArgumentException("Invalid updated data: " + String.join("-", updateValidation.getErrors()));
        }

        adopter = adopterRepository.save(adopter);
        log.info("Adopter updated successfully with ID: {}", adopterId);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse updatePreferences(Long adopterId, PreferenceUpdateRequest request) {
        log.info("Updating preferences for adopter ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Cannot update preferences - adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        adopter.setPreferredPetType(request.getPreferredPetType());
        adopter = adopterRepository.save(adopter);

        log.info("Preferences updated successfully for adopter ID: {}", adopterId);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse deactivateAdopter(Long adopterId) {
        log.info("Deactivating adopter with ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Cannot deactivate - adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        // Check if adopter is already inactive or blacklisted
        if (adopter.getStatus() == AdopterStatus.INACTIVE) {
            log.warn("Adopter ID: {} is already inactive", adopterId);
            throw new IllegalStateException("Adopter is already inactive");
        }

        if (adopter.getStatus() == AdopterStatus.BLACKLISTED) {
            log.error("Cannot deactivate blacklisted adopter ID: {}", adopterId);
            throw new IllegalStateException("Cannot deactivate blacklisted adopter");
        }

        // Check if adopter has pending adoption requests
        try {
            List<AdoptionResponse> requests = adoptionServiceClient.getRequestsByAdopter(adopterId).getBody();
            if (requests != null) {
                for(AdoptionResponse request : requests) {
                    if(request.getStatus() == AdoptionRequestStatus.PENDING) {
                        log.error("Cannot deactivate adopter ID: {} - has pending adoption requests", adopterId);
                        throw new IllegalStateException("Cannot deactivate adopter with pending adoption requests");
                    }
                }
            }
        } catch (IllegalStateException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            log.warn("Could not check adoption requests for adopter ID: {} - continuing with deactivation", adopterId, e);
            // Continue with deactivation even if service is down
        }

        adopter.setStatus(AdopterStatus.INACTIVE);
        adopter = adopterRepository.save(adopter);

        log.info("Adopter deactivated successfully with ID: {}", adopterId);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse activateAdopter(Long adopterId) {
        log.info("Activating adopter with ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Cannot activate - adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        if (adopter.getStatus() == AdopterStatus.BLACKLISTED) {
            log.error("Cannot activate blacklisted adopter ID: {}", adopterId);
            throw new IllegalStateException("Cannot activate blacklisted adopter");
        }

        if (adopter.getStatus() == AdopterStatus.ACTIVE) {
            log.warn("Adopter ID: {} is already active", adopterId);
            throw new IllegalStateException("Adopter is already active");
        }

        adopter.setStatus(AdopterStatus.ACTIVE);
        adopter = adopterRepository.save(adopter);

        log.info("Adopter activated successfully with ID: {}", adopterId);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse blacklistAdopter(Long adopterId, String reason) {
        log.info("Blacklisting adopter with ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Cannot blacklist - adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        // Validate reason is provided
        if (reason == null || reason.trim().isEmpty()) {
            log.error("Cannot blacklist adopter ID: {} - reason is required", adopterId);
            throw new IllegalArgumentException("Reason for blacklisting is required");
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        if (adopter.getStatus() == AdopterStatus.BLACKLISTED) {
            log.warn("Adopter ID: {} is already blacklisted", adopterId);
            throw new IllegalStateException("Adopter is already blacklisted");
        }

        adopter.setStatus(AdopterStatus.BLACKLISTED);
        adopter.setNotes((adopter.getNotes() != null ? adopter.getNotes() + "\n" : "") +
                "BLACKLISTED: " + reason + " on " + LocalDate.now());
        adopter = adopterRepository.save(adopter);

        // Auto-reject all pending adoption requests
        try {
            List<AdoptionResponse> responses = adoptionServiceClient.getRequestsByAdopter(adopterId).getBody();
            if (responses != null) {
                for(AdoptionResponse response : responses) {
                    if (response.getStatus() == AdoptionRequestStatus.PENDING) {
                        adoptionServiceClient.cancelAdoptionRequest(response.getRequestId(), response.getAdopterId());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not cancel adoption requests for blacklisted adopter ID: {}", adopterId, e);
            // Continue even if service is down
        }

        log.info("Adopter blacklisted successfully with ID: {} - Reason: {}", adopterId, reason);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    public boolean isAdopterActive(Long adopterId) {
        log.info("Checking if adopter is active - ID: {}", adopterId);

        // Validate adopter exists
        ValidationResponse validation = validationClient.validateAdopterExists(adopterId);
        if (!validation.isValid()) {
            log.error("Adopter not found with ID: {}", adopterId);
            throw new IllegalArgumentException(String.join("-", validation.getErrors()));
        }

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        boolean isActive = adopter.getStatus() == AdopterStatus.ACTIVE;
        log.info("Adopter ID: {} active status: {}", adopterId, isActive);

        return isActive;
    }
}