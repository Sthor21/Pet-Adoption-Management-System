package com.petadoption.adopter.entity;

import com.petadoption.contracts.enums.AdopterStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "adopters")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Adopter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long adopterId;

    // Link to Security Service (future integration)
    private Long userId;

    // Basic Contact Info (MINIMAL)
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false, length = 500)
    private String address;

    // Preferences (simple - in same entity)
    private String preferredPetType;  // "Dog", "Cat", "Rabbit", etc.

    // Registration Tracking
    private Long registeredByVolunteerId;  // Volunteer who helped register

    @Column(nullable = false)
    private LocalDate registrationDate;

    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdopterStatus status;

    @Column(length = 1000)
    private String notes;

    @PrePersist
    public void prePersist() {
        if (registrationDate == null) {
            registrationDate = LocalDate.now();
        }
        if (status == null) {
            status = AdopterStatus.ACTIVE;
        }
    }
}