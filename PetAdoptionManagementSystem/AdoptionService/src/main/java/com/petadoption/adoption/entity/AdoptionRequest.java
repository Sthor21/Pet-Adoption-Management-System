package com.petadoption.adoption.entity;

import com.petadoption.contracts.enums.AdoptionRequestStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "adoption_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdoptionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @Column(nullable = false)
    private Long petId;

    @Column(nullable = false)
    private Long adopterId;

    @Column(nullable = false)
    private LocalDate requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdoptionRequestStatus status;

    private Long approvedBy;

    private LocalDate approvalDate;

    @Column(length = 500)
    private String rejectionReason;

    private Long assistedByVolunteerId;

    @Column(length = 1000)
    private String notes;

    @PrePersist
    public void prePersist() {
        if (requestDate == null) {
            requestDate = LocalDate.now();
        }
        if (status == null) {
            status = AdoptionRequestStatus.PENDING;
        }
    }
}