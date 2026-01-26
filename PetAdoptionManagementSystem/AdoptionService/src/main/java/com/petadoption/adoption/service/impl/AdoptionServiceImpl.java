package com.petadoption.adoption.service.impl;

import com.petadoption.adoption.client.MedicalServiceClient;
import com.petadoption.adoption.client.PetServiceClient;
import com.petadoption.adoption.dto.request.AdoptionRequestDto;
import com.petadoption.adoption.dto.request.ApprovalRequest;
import com.petadoption.adoption.dto.response.AdoptionResponse;
import com.petadoption.adoption.entity.AdoptionRequest;
import com.petadoption.adoption.enums.AdoptionRequestStatus;
import com.petadoption.adoption.enums.PetAdoptionStatus;
import com.petadoption.adoption.mapper.AdoptionMapper;
import com.petadoption.adoption.repository.AdoptionRequestRepository;
import com.petadoption.adoption.service.AdoptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdoptionServiceImpl implements AdoptionService {

    private static final Logger logger = LoggerFactory.getLogger(AdoptionServiceImpl.class);
    private final AdoptionRequestRepository adoptionRepository;
    private final AdoptionMapper adoptionMapper;
    private final PetServiceClient petServiceClient;
    private final MedicalServiceClient medicalServiceClient;

    public AdoptionServiceImpl(AdoptionRequestRepository adoptionRepository, AdoptionMapper adoptionMapper, PetServiceClient petServiceClient, MedicalServiceClient medicalServiceClient) {
        this.adoptionRepository = adoptionRepository;
        this.adoptionMapper = adoptionMapper;
        this.petServiceClient = petServiceClient;
        this.medicalServiceClient = medicalServiceClient;
    }

    @Override
    @Transactional
    public AdoptionResponse submitAdoptionRequest(AdoptionRequestDto request) {
        logger.info("Submitting adoption request for pet: {} by adopter: {}",
                request.getPetId(), request.getAdopterId());

        // 1. Check if adopter already has pending request for this pet
        Optional<AdoptionRequest> existingRequest = adoptionRepository
                .findByAdopterIdAndPetIdAndStatus(
                        request.getAdopterId(),
                        request.getPetId(),
                        AdoptionRequestStatus.PENDING
                );

        if (existingRequest.isPresent()) {
            throw new IllegalArgumentException(
                    "You already have a pending request for this pet");
        }

        // 2. Validate pet is eligible for adoption
        if (!isPetEligibleForAdoption(request.getPetId())) {
            throw new IllegalArgumentException(
                    "Pet is not eligible for adoption at this time");
        }

        // 3. Create adoption request
        AdoptionRequest adoptionRequest = adoptionMapper.toEntity(request);
        adoptionRequest.setRequestDate(LocalDate.now());
        adoptionRequest.setStatus(AdoptionRequestStatus.PENDING);

        adoptionRequest = adoptionRepository.save(adoptionRequest);
        logger.info("Adoption request created with ID: {}", adoptionRequest.getRequestId());

        return enrichResponse(adoptionRequest);
    }

    @Override
    public AdoptionResponse getAdoptionRequestById(Long requestId) {
        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found"));
        return enrichResponse(request);
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByAdopter(Long adopterId) {
        return adoptionRepository.findByAdopterId(adopterId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByPet(Long petId) {
        return adoptionRepository.findByPetId(petId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByStatus(AdoptionRequestStatus status) {
        return adoptionRepository.findByStatus(status).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAllPendingRequests() {
        return getAdoptionRequestsByStatus(AdoptionRequestStatus.PENDING);
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByVolunteer(Long volunteerId) {
        return adoptionRepository.findByAssistedByVolunteerId(volunteerId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByDateRange(
            LocalDate startDate, LocalDate endDate) {
        return adoptionRepository.findByRequestDateBetween(startDate, endDate).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdoptionResponse processAdoptionRequest(Long requestId, ApprovalRequest approval,Long vetId) {
        logger.info("Processing adoption request: {} with approval: {}",
                requestId, approval.getApproved());

        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found"));

        if (request.getStatus() != AdoptionRequestStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Can only process pending requests. Current status: " + request.getStatus());
        }

        request.setApprovedBy(approval.getAssignedBy());
        request.setApprovalDate(LocalDate.now());

        if (approval.getApproved()) {
            // APPROVE
            request.setStatus(AdoptionRequestStatus.APPROVED);

            // Update pet status to ADOPTED via Pet Service
            try {
                petServiceClient.updateAdoptionStatus(request.getPetId(), PetAdoptionStatus.ADOPTED);
                logger.info("Updated pet {} status to ADOPTED", request.getPetId());
            } catch (Exception e) {
                logger.error("Failed to update pet status: {}", e.getMessage());
                throw new RuntimeException("Failed to update pet status");
            }
            try {
                byte[] certificate = medicalServiceClient.generateHealthCertificatePdf(
                        request.getPetId(),
                        vetId // Assuming vetId is 2L for this example
                );
                logger.info("Health certificate generated for pet: {}", request.getPetId());
                // TODO: Save certificate or email to adopter
            } catch (Exception e) {
                logger.warn("Failed to generate health certificate: {}", e.getMessage());
                // Don't fail adoption if certificate generation fails
            }

            // Reject all other pending requests for this pet
            rejectOtherPendingRequests(request.getPetId(), requestId);

        } else {
            // REJECT
            request.setStatus(AdoptionRequestStatus.REJECTED);
            request.setRejectionReason(approval.getRejectionReason());
        }

        request = adoptionRepository.save(request);
        logger.info("Adoption request {} status updated to: {}", requestId, request.getStatus());

        return enrichResponse(request);
    }

    @Override
    @Transactional
    public AdoptionResponse cancelAdoptionRequest(Long requestId, Long adopterId) {
        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found"));

        // Verify the request belongs to this adopter
        if (!request.getAdopterId().equals(adopterId)) {
            throw new IllegalArgumentException("You can only cancel your own requests");
        }

        if (request.getStatus() != AdoptionRequestStatus.PENDING) {
            throw new IllegalArgumentException("Can only cancel pending requests");
        }

        request.setStatus(AdoptionRequestStatus.REJECTED);
        request.setRejectionReason("Cancelled by adopter");
        request.setApprovalDate(LocalDate.now());

        request = adoptionRepository.save(request);
        return enrichResponse(request);
    }



    @Override
    public boolean isPetEligibleForAdoption(Long petId) {
        try {
            boolean isMedicallyFit = medicalServiceClient.checkAdoptionEligibility(petId);

            if (!isMedicallyFit) {
                logger.warn("Pet {} is not medically cleared for adoption", petId);
                return false;
            }

            return true;

        } catch (Exception e) {
            logger.error("Error checking pet eligibility: {}", e.getMessage());
            return false;
        }
    }

    private void rejectOtherPendingRequests(Long petId, Long approvedRequestId) {
        List<AdoptionRequest> pendingRequests = adoptionRepository
                .findByPetIdAndStatus(petId, AdoptionRequestStatus.PENDING);

        for (AdoptionRequest request : pendingRequests) {
            if (!request.getRequestId().equals(approvedRequestId)) {
                request.setStatus(AdoptionRequestStatus.REJECTED);
                request.setRejectionReason("Pet already adopted by another adopter");
                request.setApprovalDate(LocalDate.now());
                adoptionRepository.save(request);
                logger.info("Auto-rejected request {} as pet was adopted", request.getRequestId());
            }
        }
    }

    private AdoptionResponse enrichResponse(AdoptionRequest request) {
        AdoptionResponse response = adoptionMapper.toResponse(request);

        // TODO: Enrich with pet name from Pet Service
        // TODO: Enrich with adopter name from Adopter Service
        // TODO: Enrich with volunteer name from Volunteer Service

        return response;
    }
}

