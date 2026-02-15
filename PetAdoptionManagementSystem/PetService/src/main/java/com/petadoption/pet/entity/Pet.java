package com.petadoption.pet.entity;

import com.petadoption.contracts.enums.AdoptionStatus;
import com.petadoption.contracts.enums.HealthStatus;
import com.petadoption.contracts.enums.VaccinationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long petId;

    @Column(nullable = false)
    private String petName;

    @Column(nullable = false)
    private String petType;

    private String petBreed;

    @Column(nullable = false)
    private Integer ageInMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HealthStatus healthStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VaccinationStatus vaccinationStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdoptionStatus adoptionStatus;

    private String photoUrl;
}
