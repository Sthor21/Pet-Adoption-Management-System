package com.petadoption.medical.repository;
import com.petadoption.medical.entity.Vet;
import com.petadoption.contracts.enums.VetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VetRepository extends JpaRepository<Vet, Long> {

    Optional<Vet> findByVetId(Long vetId);

    List<Vet> findByStatus(VetStatus status);

    List<Vet> findBySpecialization(String specialization);
}
