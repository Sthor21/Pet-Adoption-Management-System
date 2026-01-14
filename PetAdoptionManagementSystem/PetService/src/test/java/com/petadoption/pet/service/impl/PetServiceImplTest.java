package com.petadoption.pet.service.impl;

import com.petadoption.pet.Mappers.PetMapper;
import com.petadoption.pet.dto.request.PetRequest;
import com.petadoption.pet.dto.response.PetResponse;
import com.petadoption.pet.entity.Pet;
import com.petadoption.pet.enums.AdoptionStatus;
import com.petadoption.pet.enums.HealthStatus;
import com.petadoption.pet.enums.VaccinationStatus;
import com.petadoption.pet.repository.PetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PetService Unit Tests")
class PetServiceImplTest {

    @Mock
    private PetRepository petRepository;

    @Mock
    private PetMapper petMapper;

    @InjectMocks
    private PetServiceImpl petService;

    private Pet pet;
    private PetRequest petRequest;
    private PetResponse petResponse;

    @BeforeEach
    void setUp() {
        // Setup test data before each test
        pet = new Pet();
        pet.setPetId(1L);
        pet.setPetName("Buddy");
        pet.setPetType("Dog");
        pet.setPetBreed("Golden Retriever");
        pet.setAgeInMonths(24);
        pet.setAdoptionStatus(AdoptionStatus.AVAILABLE);
        pet.setHealthStatus(HealthStatus.HEALTHY);
        pet.setVaccinationStatus(VaccinationStatus.FULLY_VACCINATED);
        pet.setPhotoUrl("http://example.com/buddy.jpg");

        petRequest = new PetRequest();
        petRequest.setPetName("Buddy");
        petRequest.setPetType("Dog");
        petRequest.setPetBreed("Golden Retriever");
        petRequest.setAgeInMonths(24);
        petRequest.setAdoptionStatus(AdoptionStatus.AVAILABLE);
        petRequest.setHealthStatus(HealthStatus.HEALTHY);
        petRequest.setVaccinationStatus(VaccinationStatus.FULLY_VACCINATED);
        petRequest.setPhotoUrl("http://example.com/buddy.jpg");

        petResponse = new PetResponse();
        petResponse.setPetId(1L);
        petResponse.setPetName("Buddy");
        petResponse.setPetType("Dog");
        petResponse.setPetBreed("Golden Retriever");
        petResponse.setAgeInMonths(24);
    }

    // ==================== CREATE PET TESTS ====================

    @Test
    @DisplayName("Should create pet successfully when valid request is provided")
    void createPet_Success() {
        // Arrange
        when(petMapper.toPetEntity(petRequest)).thenReturn(pet);
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act
        PetResponse result = petService.createPet(petRequest);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals("Buddy", result.getPetName(), "Pet name should match");
        assertEquals("Dog", result.getPetType(), "Pet type should match");

        // Verify interactions
        verify(petMapper, times(1)).toPetEntity(petRequest);
        verify(petRepository, times(1)).save(any(Pet.class));
        verify(petMapper, times(1)).toPetResponse(pet);
    }

    @Test
    @DisplayName("Should throw exception when pet entity is null")
    void createPet_ThrowsException_WhenPetIsNull() {
        // Arrange
        when(petMapper.toPetEntity(petRequest)).thenReturn(null);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> petService.createPet(petRequest),
                "Should throw IllegalArgumentException"
        );

        assertEquals("Invalid pet data", exception.getMessage());
        verify(petRepository, never()).save(any(Pet.class));
    }

    // ==================== GET PET BY ID TESTS ====================

    @Test
    @DisplayName("Should retrieve pet successfully when valid ID is provided")
    void getPetById_Success() {
        // Arrange
        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act
        PetResponse result = petService.getPetById(1L);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(1L, result.getPetId(), "Pet ID should match");
        assertEquals("Buddy", result.getPetName(), "Pet name should match");

        verify(petRepository, times(2)).findByPetId(1L);
        verify(petMapper, times(1)).toPetResponse(pet);
    }

    @Test
    @DisplayName("Should throw exception when pet is not found")
    void getPetById_ThrowsException_WhenNotFound() {
        // Arrange
        when(petRepository.findByPetId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> petService.getPetById(999L),
                "Should throw IllegalArgumentException"
        );

        assertEquals("Pet not found", exception.getMessage());
    }

    // ==================== UPDATE PET TESTS ====================

    @Test
    @DisplayName("Should update pet successfully when valid data is provided")
    void updatePet_Success() {
        // Arrange
        petRequest.setPetName("Max");
        petRequest.setAgeInMonths(36);

        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act
        PetResponse result = petService.updatePet(1L, petRequest);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals("Max", pet.getPetName(), "Pet name should be updated");
        assertEquals(36, pet.getAgeInMonths(), "Age should be updated");

        verify(petRepository, times(2)).findByPetId(1L);
        verify(petRepository, times(1)).save(any(Pet.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent pet")
    void updatePet_ThrowsException_WhenNotFound() {
        // Arrange
        when(petRepository.findByPetId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> petService.updatePet(999L, petRequest),
                "Should throw IllegalArgumentException"
        );

        assertEquals("Pet not found", exception.getMessage());
        verify(petRepository, never()).save(any(Pet.class));
    }

    // ==================== DELETE PET TESTS ====================

    @Test
    @DisplayName("Should delete pet successfully when valid ID is provided")
    void deletePet_Success() {
        // Arrange
        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        doNothing().when(petRepository).deleteByPetId(1L);

        // Act
        petService.deletePet(1L);

        // Assert
        verify(petRepository, times(1)).findByPetId(1L);
        verify(petRepository, times(1)).deleteByPetId(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent pet")
    void deletePet_ThrowsException_WhenNotFound() {
        // Arrange
        when(petRepository.findByPetId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> petService.deletePet(999L),
                "Should throw IllegalArgumentException"
        );

        assertEquals("Pet not found", exception.getMessage());
        verify(petRepository, never()).deleteByPetId(anyLong());
    }

    // ==================== UPDATE ADOPTION STATUS TESTS ====================

    @Test
    @DisplayName("Should update adoption status successfully")
    void updateAdoptionStatus_Success() {
        // Arrange
        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act
        PetResponse result = petService.updateAdoptionStatus(1L, AdoptionStatus.ADOPTED);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(AdoptionStatus.ADOPTED, pet.getAdoptionStatus(), "Status should be updated");

        verify(petRepository, times(2)).findByPetId(1L);
        verify(petRepository, times(1)).save(pet);
    }

    @Test
    @DisplayName("Should throw exception when updating status of non-existent pet")
    void updateAdoptionStatus_ThrowsException_WhenNotFound() {
        // Arrange
        when(petRepository.findByPetId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> petService.updateAdoptionStatus(999L, AdoptionStatus.ADOPTED),
                "Should throw IllegalArgumentException"
        );

        verify(petRepository, never()).save(any(Pet.class));
    }

    // ==================== UPDATE HEALTH STATUS TESTS ====================

    @Test
    @DisplayName("Should update health status successfully")
    void updateHealthStatus_Success() {
        // Arrange
        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act
        PetResponse result = petService.updateHealthStatus(1L, HealthStatus.UNDER_TREATMENT);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(HealthStatus.UNDER_TREATMENT, pet.getHealthStatus(), "Health status should be updated");

        verify(petRepository, times(2)).findByPetId(1L);
        verify(petRepository, times(1)).save(pet);
    }

    @Test
    @DisplayName("Should throw exception when updating health status of non-existent pet")
    void updateHealthStatus_ThrowsException_WhenNotFound() {
        // Arrange
        when(petRepository.findByPetId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> petService.updateHealthStatus(999L, HealthStatus.UNDER_TREATMENT),
                "Should throw IllegalArgumentException"
        );

        verify(petRepository, never()).save(any(Pet.class));
    }

    // ==================== EDGE CASE TESTS ====================

    @Test
    @DisplayName("Should handle multiple status updates correctly")
    void updateMultipleStatuses_Success() {
        // Arrange
        when(petRepository.findByPetId(1L)).thenReturn(Optional.of(pet));
        when(petRepository.save(any(Pet.class))).thenReturn(pet);
        when(petMapper.toPetResponse(pet)).thenReturn(petResponse);

        // Act - Update adoption status
        petService.updateAdoptionStatus(1L, AdoptionStatus.RESERVED);

        // Act - Update health status
        petService.updateHealthStatus(1L, HealthStatus.UNDER_TREATMENT);

        // Assert
        assertEquals(AdoptionStatus.RESERVED, pet.getAdoptionStatus());
        assertEquals(HealthStatus.UNDER_TREATMENT, pet.getHealthStatus());

        verify(petRepository, times(2)).save(pet);
    }
}