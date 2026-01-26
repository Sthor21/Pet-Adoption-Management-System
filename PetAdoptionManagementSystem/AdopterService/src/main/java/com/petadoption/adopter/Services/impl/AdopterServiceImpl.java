package com.petadoption.adopter.Services.impl;

import com.petadoption.adopter.Services.AdopterService;
import com.petadoption.adopter.client.AdoptionServiceClient;
import com.petadoption.adopter.dto.request.AdopterRegistrationRequest;
import com.petadoption.adopter.dto.request.AdopterUpdateRequest;
import com.petadoption.adopter.dto.request.PreferenceUpdateRequest;
import com.petadoption.adopter.dto.response.AdopterResponse;
import com.petadoption.adopter.dto.response.AdoptionResponse;
import com.petadoption.adopter.entity.Adopter;
import com.petadoption.adopter.enums.AdopterStatus;
import com.petadoption.adopter.enums.AdoptionRequestStatus;
import com.petadoption.adopter.mapper.AdopterMapper;
import com.petadoption.adopter.repository.AdopterRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AdopterServiceImpl implements AdopterService {
    private final AdopterRepository adopterRepository;
    private final AdopterMapper adopterMapper;
    private final AdoptionServiceClient adoptionServiceClient;

    public AdopterServiceImpl(AdopterRepository adopterRepository, AdopterMapper adopterMapper, AdoptionServiceClient adoptionServiceClient) {
        this.adopterRepository = adopterRepository;
        this.adopterMapper = adopterMapper;
        this.adoptionServiceClient = adoptionServiceClient;
    }

    @Override
    public AdopterResponse registerAdopter(AdopterRegistrationRequest request) {
        Adopter adopter = adopterMapper.toEntity(request);
        adopterRepository.save(adopter);
        return adopterMapper.toResponse(adopter);
    }

    @Override
    public AdopterResponse getAdopterById(Long adopterId) {
        Optional<Adopter> optionalAdopter = adopterRepository.findByAdopterId(adopterId);
        if(optionalAdopter.isEmpty()) {
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public AdopterResponse getAdopterByEmail(String email) {
        Optional<Adopter> optionalAdopter = adopterRepository.findByEmail(email);
        if(optionalAdopter.isEmpty()) {
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public AdopterResponse getAdopterByUserId(Long userId) {
        Optional<Adopter> optionalAdopter = adopterRepository.findByUserId(userId);
        if(optionalAdopter.isEmpty()) {
            throw new RuntimeException("Adopter not found");
        }
        return adopterMapper.toResponse(optionalAdopter.get());
    }

    @Override
    public Page<AdopterResponse> getAllAdopters(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findAll(pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByStatus(AdopterStatus status,int page , int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByStatus(status,pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByVolunteer(Long volunteerId,int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByRegisteredByVolunteerId(volunteerId,pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public Page<AdopterResponse> getAdoptersByDateRange(LocalDate startDate, LocalDate endDate,int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByRegistrationDateBetween(startDate,endDate,pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    public List<AdopterResponse> searchAdoptersByName(String name) {
        return adopterRepository.searchByName(name).stream()
                .map(adopterMapper::toResponse)
                .toList();
    }

    @Override
    public Page<AdopterResponse> getAdoptersByPreference(String petType,int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Adopter> adoptersPage = adopterRepository.findByStatusAndPreferredPetType(AdopterStatus.ACTIVE,petType,pageable);
        return adoptersPage.map(adopterMapper::toResponse);
    }

    @Override
    @Transactional
    public AdopterResponse updateAdopter(Long adopterId, AdopterUpdateRequest request) {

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

        adopter = adopterRepository.save(adopter);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse updatePreferences(Long adopterId, PreferenceUpdateRequest request) {

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        adopter.setPreferredPetType(request.getPreferredPetType());
        adopter = adopterRepository.save(adopter);

        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse deactivateAdopter(Long adopterId) {

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        // Check if adopter has pending adoption requests
        try {
            List<AdoptionResponse> requests = adoptionServiceClient.getRequestsByAdopter(adopterId).getBody();
            for(AdoptionResponse request : requests) {
                if(request.getStatus()==(AdoptionRequestStatus.PENDING)) {
                    throw new IllegalStateException("Cannot deactivate adopter with pending adoption requests");
                }
            }
        } catch (Exception e) {
            // Continue with deactivation even if service is down
        }

        adopter.setStatus(AdopterStatus.INACTIVE);
        adopter = adopterRepository.save(adopter);
        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse activateAdopter(Long adopterId) {

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        if (adopter.getStatus() == AdopterStatus.BLACKLISTED) {
            throw new IllegalStateException("Cannot activate blacklisted adopter");
        }

        adopter.setStatus(AdopterStatus.ACTIVE);
        adopter = adopterRepository.save(adopter);
        return adopterMapper.toResponse(adopter);
    }

    @Override
    @Transactional
    public AdopterResponse blacklistAdopter(Long adopterId, String reason) {

        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        adopter.setStatus(AdopterStatus.BLACKLISTED);
        adopter.setNotes((adopter.getNotes() != null ? adopter.getNotes() + "\n" : "") +
                "BLACKLISTED: " + reason + " on " + LocalDate.now());
        adopter = adopterRepository.save(adopter);
        // Auto-reject all pending adoption requests
        List<AdoptionResponse> responses = adoptionServiceClient.getRequestsByAdopter(adopterId).getBody();
        for(AdoptionResponse response : responses) {
            if (response.getStatus() == AdoptionRequestStatus.PENDING) {
                adoptionServiceClient.cancelAdoptionRequest(response.getRequestId(), response.getAdopterId());
            }
        }
        // adoptionServiceClient.rejectAllPendingRequests(adopterId, "Adopter blacklisted");
        return adopterMapper.toResponse(adopter);
    }

    @Override
    public boolean isAdopterActive(Long adopterId) {
        Adopter adopter = adopterRepository.findByAdopterId(adopterId)
                .orElseThrow(() -> new IllegalArgumentException("Adopter not found"));

        return adopter.getStatus() == AdopterStatus.ACTIVE;
    }
}
