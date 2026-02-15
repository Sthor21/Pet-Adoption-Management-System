package com.petadoption.pet.service;

    import com.petadoption.contracts.dtos.request.DailyObservationRequest;
    import com.petadoption.contracts.dtos.response.DailyObservationResponse;
    import com.petadoption.pet.entity.DailyObservation;

    import java.time.LocalDate;
    import java.util.List;

    public interface DailyObservationService {

        DailyObservationResponse create(DailyObservationRequest observation);

        DailyObservationResponse getById(Long id);

        List<DailyObservationResponse> getByPetId(Long petId);

        List<DailyObservationResponse> findByPetIdAndDateRange(Long petId, LocalDate startDate, LocalDate endDate);

        DailyObservationResponse update(Long id, DailyObservationRequest updated);

        void delete(Long id);

        long countByPetId(Long petId);
    }