package com.petadoption.adoption.service.impl;

import com.petadoption.adoption.client.MedicalServiceClient;
import com.petadoption.adoption.client.PetServiceClient;
import com.petadoption.adoption.client.ValidationClient;
import com.petadoption.contracts.dtos.request.AdoptionRequestDto;
import com.petadoption.contracts.dtos.request.ApprovalRequest;
import com.petadoption.contracts.dtos.response.AdoptionResponse;
import com.petadoption.contracts.dtos.response.ValidationResponse;
import com.petadoption.adoption.entity.AdoptionRequest;
import com.petadoption.contracts.enums.AdoptionRequestStatus;
import com.petadoption.contracts.enums.PetAdoptionStatus;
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
    private final ValidationClient validationClient;

    public AdoptionServiceImpl(
            AdoptionRequestRepository adoptionRepository,
            AdoptionMapper adoptionMapper,
            PetServiceClient petServiceClient,
            MedicalServiceClient medicalServiceClient,
            ValidationClient validationClient) {
        this.adoptionRepository = adoptionRepository;
        this.adoptionMapper = adoptionMapper;
        this.petServiceClient = petServiceClient;
        this.medicalServiceClient = medicalServiceClient;
        this.validationClient = validationClient;
    }

    @Override
    @Transactional
    public AdoptionResponse submitAdoptionRequest(AdoptionRequestDto request) {
        logger.info("Submitting adoption request for pet: {} by adopter: {}",
                request.getPetId(), request.getAdopterId());

        // Validate adoption request data
        try {
            ValidationResponse validation = validationClient.validateAdoption(request);
            if (!validation.isValid()) {
                logger.error("Adoption request validation failed: {}", validation.getErrors());
                throw new IllegalArgumentException("Invalid adoption request: " + String.join(" -  ", validation.getErrors()));
            }
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw validation exceptions
        } catch (Exception e) {
            logger.error("Failed to validate adoption request: {}", e.getMessage(), e);
            throw new RuntimeException("Validation service unavailable. Please try again later.");
        }

        // Check if adopter already has pending request for this pet
        Optional<AdoptionRequest> existingRequest = adoptionRepository
                .findByAdopterIdAndPetIdAndStatus(
                        request.getAdopterId(),
                        request.getPetId(),
                        AdoptionRequestStatus.PENDING
                );

        if (existingRequest.isPresent()) {
            logger.warn("Adopter {} already has pending request for pet {}",
                    request.getAdopterId(), request.getPetId());
            throw new IllegalArgumentException(
                    "You already have a pending request for this pet");
        }

        // Validate pet is eligible for adoption
        if (!isPetEligibleForAdoption(request.getPetId())) {
            logger.error("Pet {} is not eligible for adoption", request.getPetId());
            throw new IllegalArgumentException(
                    "Pet is not eligible for adoption at this time");
        }

        // Create adoption request
        AdoptionRequest adoptionRequest = adoptionMapper.toEntity(request);
        adoptionRequest.setRequestDate(LocalDate.now());
        adoptionRequest.setStatus(AdoptionRequestStatus.PENDING);

        adoptionRequest = adoptionRepository.save(adoptionRequest);
        logger.info("Adoption request created with ID: {}", adoptionRequest.getRequestId());

        return enrichResponse(adoptionRequest);
    }

    @Override
    public AdoptionResponse getAdoptionRequestById(Long requestId) {
        logger.info("Fetching adoption request by ID: {}", requestId);

        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found with ID: " + requestId));
        return enrichResponse(request);
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByAdopter(Long adopterId) {
        logger.info("Fetching adoption requests for adopter: {}", adopterId);

        return adoptionRepository.findByAdopterId(adopterId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByPet(Long petId) {
        logger.info("Fetching adoption requests for pet: {}", petId);

        return adoptionRepository.findByPetId(petId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByStatus(AdoptionRequestStatus status) {
        logger.info("Fetching adoption requests by status: {}", status);

        return adoptionRepository.findByStatus(status).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAllPendingRequests() {
        logger.info("Fetching all pending adoption requests");

        return getAdoptionRequestsByStatus(AdoptionRequestStatus.PENDING);
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByVolunteer(Long volunteerId) {
        logger.info("Fetching adoption requests by volunteer: {}", volunteerId);

        return adoptionRepository.findByAssistedByVolunteerId(volunteerId).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AdoptionResponse> getAdoptionRequestsByDateRange(
            LocalDate startDate, LocalDate endDate) {
        logger.info("Fetching adoption requests between {} and {}", startDate, endDate);

        return adoptionRepository.findByRequestDateBetween(startDate, endDate).stream()
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AdoptionResponse processAdoptionRequest(Long requestId, ApprovalRequest approval, Long vetId) {
        logger.info("Processing adoption request: {} with approval: {}",
                requestId, approval.getApproved());

        // Validate request exists
        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found with ID: " + requestId));

        // Validate request is in PENDING status
        if (request.getStatus() != AdoptionRequestStatus.PENDING) {
            logger.error("Cannot process request {} - current status: {}", requestId, request.getStatus());
            throw new IllegalArgumentException(
                    "Can only process pending requests. Current status: " + request.getStatus());
        }

        // If approving, validate pet is still eligible
        if (approval.getApproved()) {
            logger.info("Validating pet eligibility for approval of request: {}", requestId);

            if (!isPetEligibleForAdoption(request.getPetId())) {
                logger.error("Pet {} is no longer eligible for adoption", request.getPetId());
                throw new IllegalArgumentException(
                        "Pet is no longer eligible for adoption. Cannot approve request.");
            }
        }

        // Validate approval details
        if (approval.getApproved() == null) {
            throw new IllegalArgumentException("Approval decision (approved/rejected) is required");
        }

        if (!approval.getApproved() && (approval.getRejectionReason() == null || approval.getRejectionReason().trim().isEmpty())) {
            logger.error("Rejection reason is required when rejecting request {}", requestId);
            throw new IllegalArgumentException("Rejection reason is required when rejecting a request");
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
                logger.error("Failed to update pet status: {}", e.getMessage(), e);
                throw new RuntimeException("Failed to update pet status. Please try again.");
            }

            // Generate health certificate
            try {
                byte[] certificate = medicalServiceClient.generateHealthCertificatePdf(
                        request.getPetId(),
                        vetId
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
            logger.info("Request {} rejected with reason: {}", requestId, approval.getRejectionReason());
        }

        request = adoptionRepository.save(request);
        logger.info("Adoption request {} status updated to: {}", requestId, request.getStatus());

        return enrichResponse(request);
    }

    @Override
    @Transactional
    public AdoptionResponse cancelAdoptionRequest(Long requestId, Long adopterId) {
        logger.info("Cancelling adoption request {} by adopter {}", requestId, adopterId);

        AdoptionRequest request = adoptionRepository.findByRequestId(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Adoption request not found with ID: " + requestId));

        // Verify the request belongs to this adopter
        if (!request.getAdopterId().equals(adopterId)) {
            logger.error("Adopter {} attempted to cancel request {} which belongs to adopter {}",
                    adopterId, requestId, request.getAdopterId());
            throw new IllegalArgumentException("You can only cancel your own requests");
        }

        if (request.getStatus() != AdoptionRequestStatus.PENDING) {
            logger.error("Cannot cancel request {} - current status: {}", requestId, request.getStatus());
            throw new IllegalArgumentException(
                    "Can only cancel pending requests. Current status: " + request.getStatus());
        }

        request.setStatus(AdoptionRequestStatus.REJECTED);
        request.setRejectionReason("Cancelled by adopter");
        request.setApprovalDate(LocalDate.now());

        request = adoptionRepository.save(request);
        logger.info("Adoption request {} cancelled successfully", requestId);

        return enrichResponse(request);
    }

    @Override
    public boolean isPetEligibleForAdoption(Long petId) {
        logger.info("Checking adoption eligibility for pet: {}", petId);

        try {
            // Use validation service to check eligibility
            ValidationResponse validation = validationClient.validateAdoptionEligibility(petId);

            if (!validation.isValid()) {
                logger.warn("Pet {} is not eligible for adoption: {}", petId, String.join(" -  ", validation.getErrors()));
                return false;
            }

            logger.info("Pet {} is eligible for adoption", petId);
            return true;

        } catch (Exception e) {
            logger.error("Error checking pet eligibility for pet {}: {}", petId, e.getMessage(), e);
            // Return false if validation service is unavailable
            return false;
        }
    }

    private void rejectOtherPendingRequests(Long petId, Long approvedRequestId) {
        logger.info("Rejecting other pending requests for pet: {} (approved request: {})",
                petId, approvedRequestId);

        List<AdoptionRequest> pendingRequests = adoptionRepository
                .findByPetIdAndStatus(petId, AdoptionRequestStatus.PENDING);

        int rejectedCount = 0;
        for (AdoptionRequest request : pendingRequests) {
            if (!request.getRequestId().equals(approvedRequestId)) {
                request.setStatus(AdoptionRequestStatus.REJECTED);
                request.setRejectionReason("Pet already adopted by another adopter");
                request.setApprovalDate(LocalDate.now());
                adoptionRepository.save(request);
                rejectedCount++;
                logger.info("Auto-rejected request {} as pet was adopted", request.getRequestId());
            }
        }

        logger.info("Auto-rejected {} pending requests for pet {}", rejectedCount, petId);
    }

    private AdoptionResponse enrichResponse(AdoptionRequest request) {
        AdoptionResponse response = adoptionMapper.toResponse(request);

        // TODO: Enrich with pet name from Pet Service
        // TODO: Enrich with adopter name from Adopter Service
        // TODO: Enrich with volunteer name from Volunteer Service

        return response;
    }
}